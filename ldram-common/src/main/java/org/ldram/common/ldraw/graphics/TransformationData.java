/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2009 Joel McNary
 */
package org.ldram.common.ldraw.graphics;

import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.LUDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.RealVector;

/**
 * TransformationData is a mmore human-readable version of a Transformation
 * Matrix The two types can be converted one from another
 * 
 * TransformationData presents position, rotation, and scale as separate
 * entities, rather than combined into a single matrix.
 * 
 * @author Joel
 */
public class TransformationData {

	private ThreeDPoint position;
	private RotationData rotation;
	private ScaleData scale;

	public static TransformationData copyOf(TransformationData that) {
		if (that == null) {
			return null;
		} else {
			return that.createCopy();
		}
	}

	public TransformationData(TransformationData data) {
		this(ThreeDPoint.copyOf(data.position), RotationData.copyOf(data.rotation), ScaleData.copyOf(data.scale));
	}

	public TransformationData(ThreeDPoint translation, RotationData rotation, ScaleData scale) {
		this.position = translation;
		this.rotation = rotation;
		this.scale = scale;
	}

	public TransformationData(TransformationMatrix m) {
		this.setPosition(m.getOrigin().createCopy());
		double scaleX = this.calculateScaleX(m);
		double scaleY = this.calculateScaleY(m);
		double scaleZ = this.calculateScaleZ(m);

		RealMatrix rotScale = TransformationData.extractRotScaleMatrix(m);
		double determinant = new LUDecomposition(rotScale).getDeterminant();

		if (determinant < 0.0) {
			scaleX *= -1;
		}

		this.setScale(new ScaleData(scaleX, scaleY, scaleZ));

		double xFactor = scaleX == 0.0 ? 1.0 : 1.0 / scaleX;
		double yFactor = scaleY == 0.0 ? 1.0 : 1.0 / scaleY;
		double zFactor = scaleZ == 0.0 ? 1.0 : 1.0 / scaleZ;
		RealMatrix scaleDivisor = new Array2DRowRealMatrix(new double[][] {
					{ xFactor, 0, 0 },
					{ 0, yFactor, 0 },
					{ 0, 0, zFactor }
		});

		RealMatrix r = scaleDivisor.multiply(rotScale);

		RotationData data = this.getRotationData(r);
		this.setRotation(data);
	}

	public TransformationData() {
		this(new ThreeDPoint(), new RotationData(), new ScaleData());

	}

	private static RealMatrix extractRotScaleMatrix(TransformationMatrix m) {
		return m.getMatrix();
	}

	private double calculateScaleX(TransformationMatrix m) {
		return this.calculateScale(m.getMatrix().getRowVector(0));
	}

	private double calculateScaleY(TransformationMatrix m) {
		return this.calculateScale(m.getMatrix().getRowVector(1));
	}

	private double calculateScaleZ(TransformationMatrix m) {
		return this.calculateScale(m.getMatrix().getRowVector(1));
	}

	private double calculateScale(RealVector rowVector) {
		return rowVector.getNorm();
	}

	/**
	 * @return Returns the position.
	 */
	public ThreeDPoint getPosition() {
		return position;
	}

	/**
	 * @param position The position to set.
	 */
	public void setPosition(ThreeDPoint position) {
		this.position = position;
	}

	/**
	 * @return Returns the rotation.
	 */
	public RotationData getRotation() {
		return rotation;
	}

	/**
	 * @param rotation The rotation to set.
	 */
	public void setRotation(RotationData rotation) {
		this.rotation = rotation;
	}

	/**
	 * @return Returns the scale.
	 */
	public ScaleData getScale() {
		return scale;
	}

	/**
	 * @param scale The scale to set.
	 */
	public void setScale(ScaleData scale) {
		this.scale = scale;
	}

	public String toString() {
		StringBuffer aBuffer = new StringBuffer("[");
		aBuffer.append(position.toString() + " ");
		aBuffer.append(rotation.toString() + " ");
		aBuffer.append(scale.toString() + "]");
		return aBuffer.toString();
	}

	public TransformationMatrix getTransformation() {
		RealMatrix rotMatrix = this.getXYZRotationMatrix();

		double xScale = scale.getXScale();
		double yScale = scale.getYScale();
		double zScale = scale.getZScale();

		RealMatrix scaleMatrix = new Array2DRowRealMatrix(new double[][] {
					{ xScale, 0, 0 },
					{ 0, yScale, 0 },
					{ 0, 0, zScale }
		});

		double[][] composite = scaleMatrix.multiply(rotMatrix).getData();

		return new TransformationMatrix(
				this.getPosition().createCopy(),
				composite[0][0], composite[0][1], composite[0][2],
				composite[1][0], composite[1][1], composite[1][2],
				composite[2][0], composite[2][1], composite[2][2]);
	}

	private RealMatrix getXYZRotationMatrix() {
		double sinX = Math.sin(Math.toRadians(rotation.getPitch()));
		double cosX = Math.cos(Math.toRadians(rotation.getPitch()));

		double sinY = Math.sin(Math.toRadians(rotation.getYaw()));
		double cosY = Math.cos(Math.toRadians(rotation.getYaw()));

		double sinZ = Math.sin(Math.toRadians(rotation.getRoll()));
		double cosZ = Math.cos(Math.toRadians(rotation.getRoll()));

		double m11 = cosY * cosZ;
		double m12 = cosZ * sinX * sinY - cosX * sinZ;
		double m13 = cosX * cosZ * sinY + sinX * sinZ;

		double m21 = cosY * sinZ;
		double m22 = cosX * cosZ + sinX * sinY * sinZ;
		double m23 = cosX * sinY * sinZ - cosZ * sinX;

		double m31 = -1 * sinY;
		double m32 = cosY * sinX;
		double m33 = cosY * cosX;

		return new Array2DRowRealMatrix(new double[][] {
					{ m11, m12, m13 },
					{ m21, m22, m23 },
					{ m31, m32, m33 }
		});
	}

	private RotationData getRotationData(RealMatrix r) {
		double rotationZ;
		double rotationX;
		// tangent = sine/cosine
		// First, determine the yaw.
		double radY = Math.asin(-1 * r.getEntry(2, 0));
		double rotationY = Math.toDegrees(radY);
		double cosY = Math.cos(radY);

		// If cosY ~= 0, then Gimball Lock has occurred
		// And it becomes impossible to tell Pitch/Roll rotation
		// Apart. Simply designate pitch to be 0 and
		// then calculate for roll.

		if (Math.abs(cosY) < 0.0000001) { // Has Gimball Lock occurred?
			rotationX = 0.0;
			rotationZ = Math.toDegrees(Math.atan2(r.getEntry(1, 2), r.getEntry(1, 1)));

		} else { // Gimball lock has not occurred
			rotationZ = Math.toDegrees(Math.atan2(r.getEntry(1, 0), r.getEntry(0, 0)));
			rotationX = Math.toDegrees(Math.atan2(r.getEntry(2, 1), r.getEntry(2, 2)));
		}

		return new RotationData(rotationX, rotationY, rotationZ);
	}

	/*
	 * (non-Javadoc)
	 * @see java.lang.Object#clone()
	 */
	public TransformationData createCopy() {
		return new TransformationData(this);
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((this.position == null) ? 0 : this.position.hashCode());
		result = prime * result
				+ ((this.rotation == null) ? 0 : this.rotation.hashCode());
		result = prime * result
				+ ((this.scale == null) ? 0 : this.scale.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		TransformationData other = (TransformationData) obj;
		if (this.position == null) {
			if (other.position != null) {
				return false;
			}
		} else if (!this.position.equals(other.position)) {
			return false;
		}
		if (this.rotation == null) {
			if (other.rotation != null) {
				return false;
			}
		} else if (!this.rotation.equals(other.rotation)) {
			return false;
		}
		if (this.scale == null) {
			if (other.scale != null) {
				return false;
			}
		} else if (!this.scale.equals(other.scale)) {
			return false;
		}
		return true;
	}

}
