/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.graphics;

import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.util.Precision;
import org.ldram.common.ldraw.util.LDrawFileWriter;

import lombok.Getter;
import lombok.Setter;

/**
 * Transformation Matrix represents in internal representation of a
 * Transformation as a 3x3 rotation/scale matrix. with an additional ThreeDPoint
 * as the origin. This can be converted to A 4x4 matrix with the upper-left 3x3
 * submatrix is the rotational data, the rightmost column is the origin point,
 * and the bottom row is a static [ 0 0 0 1].
 * 
 * @author Joel
 */
@Getter
@Setter
public class TransformationMatrix {

	public static TransformationMatrix copyOf(TransformationMatrix that) {
		if (that == null) {
			return null;
		} else {
			return that.createCopy();
		}
	}

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++ MEMBER VARIABLES ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	protected RealMatrix rotationScaleMatrix;

	protected ThreeDPoint origin;

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * +++++++++++ GET METHODS ++++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	public TransformationMatrix() {
		this(new ThreeDPoint(),
				new double[][] { new double[] { 1.0, 0.0, 0.0 },
							new double[] { 0.0, 1.0, 0.0 },
							new double[] { 0.0, 0.0, 1.0 } });
	}

	public TransformationMatrix(ThreeDPoint origin, double[][] matrix) {
		this(origin, new Array2DRowRealMatrix(matrix));
	}

	public TransformationMatrix(ThreeDPoint origin, RealMatrix matrix) {
		this.setOrigin(origin);
		this.setRotationScaleMatrix(matrix);
	}

	public TransformationMatrix(TransformationMatrix that) {
		this(that.origin == null ? null : that.origin.createCopy(),
				that.rotationScaleMatrix == null ? null
						: new Array2DRowRealMatrix(
								that.rotationScaleMatrix.getData()));
	}

	public TransformationMatrix createCopy() {
		return new TransformationMatrix(this);
	}

	public TransformationMatrix(ThreeDPoint origin, double c11, double c12,
			double c13, double c21, double c22, double c23, double c31,
			double c32, double c33) {
		this(origin,
				new double[][] { new double[] { c11, c12, c13 },
							new double[] { c21, c22, c23 },
							new double[] { c31, c32, c33 } });
	}

	/**
	 * matrix has the TranslateVector in x= [0][3], y= [1][3], and z=[2][3]
	 * 
	 * @param matrix
	 */
	public TransformationMatrix(double[][] matrix) {
		this(new Array2DRowRealMatrix(matrix));
	}

	public TransformationMatrix(RealMatrix matrix) {
		int rows = matrix.getRowDimension();
		int columns = matrix.getColumnDimension();
		if (rows == 3 && columns == 3) {
			origin = new ThreeDPoint();
			rotationScaleMatrix = matrix;
		} else if ((rows == 3 || rows == 4) && columns == 4) {
			origin = new ThreeDPoint(matrix.getEntry(0, 3),
					matrix.getEntry(1, 3), matrix.getEntry(2, 3));
			rotationScaleMatrix = new Array2DRowRealMatrix(new double[][] {
						new double[] { matrix.getEntry(0, 0), matrix.getEntry(0, 1),
									matrix.getEntry(0, 2) },
						new double[] { matrix.getEntry(1, 0), matrix.getEntry(1, 1),
									matrix.getEntry(1, 2) },
						new double[] { matrix.getEntry(2, 0), matrix.getEntry(2, 1),
									matrix.getEntry(2, 2) }, });
		} else {
			throw new IllegalArgumentException(
					"Only 3x3, 3x4, and 4x4 matricies can be used to create Transformation data");
		}
	}

	/**
	 * Returns the line representation of the Transformation matrix This is the
	 * Origin Point followed by the Rotation/Scale matrix. All numbers are taken
	 * to 5 decimal places.
	 * 
	 * @return
	 */
	public String getLine() {
		StringBuffer buffer = new StringBuffer();
		buffer.append(origin.getLine() + " ");
		buffer.append(LDrawFileWriter
				.doubleToPlaces(rotationScaleMatrix.getEntry(0, 0), 5) + " ");
		buffer.append(LDrawFileWriter
				.doubleToPlaces(rotationScaleMatrix.getEntry(0, 1), 5) + " ");
		buffer.append(LDrawFileWriter
				.doubleToPlaces(rotationScaleMatrix.getEntry(0, 2), 5) + " ");
		buffer.append(LDrawFileWriter
				.doubleToPlaces(rotationScaleMatrix.getEntry(1, 0), 5) + " ");
		buffer.append(LDrawFileWriter
				.doubleToPlaces(rotationScaleMatrix.getEntry(1, 1), 5) + " ");
		buffer.append(LDrawFileWriter
				.doubleToPlaces(rotationScaleMatrix.getEntry(1, 2), 5) + " ");
		buffer.append(LDrawFileWriter
				.doubleToPlaces(rotationScaleMatrix.getEntry(2, 0), 5) + " ");
		buffer.append(LDrawFileWriter
				.doubleToPlaces(rotationScaleMatrix.getEntry(2, 1), 5) + " ");
		buffer.append(LDrawFileWriter
				.doubleToPlaces(rotationScaleMatrix.getEntry(2, 2), 5));
		return buffer.toString();
	}

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * +++++++++ RELATION METHODS ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++++ OTHER METHODS +++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	public ThreeDPoint transform(ThreeDPoint point) {
		double u = point.getX();
		double v = point.getY();
		double w = point.getZ();

		double uPrime = rotationScaleMatrix.getEntry(0, 0) * u
				+ rotationScaleMatrix.getEntry(0, 1) * v
				+ rotationScaleMatrix.getEntry(0, 2) * w + origin.getX();
		double vPrime = rotationScaleMatrix.getEntry(1, 0) * u
				+ rotationScaleMatrix.getEntry(1, 1) * v
				+ rotationScaleMatrix.getEntry(1, 2) * w + origin.getY();
		double wPrime = rotationScaleMatrix.getEntry(2, 0) * u
				+ rotationScaleMatrix.getEntry(2, 1) * v
				+ rotationScaleMatrix.getEntry(2, 2) * w + origin.getZ();

		return new ThreeDPoint(uPrime, vPrime, wPrime);
	}

	public RealMatrix getMatrix() {
		return this.rotationScaleMatrix;
	}

	public RealMatrix getMatrixWithTranslate() {
		return new Array2DRowRealMatrix(new double[][] {
					{ rotationScaleMatrix.getEntry(0, 0),
								rotationScaleMatrix.getEntry(0, 1),
								rotationScaleMatrix.getEntry(0, 2), origin.getX() },
					{ rotationScaleMatrix.getEntry(1, 0),
								rotationScaleMatrix.getEntry(1, 1),
								rotationScaleMatrix.getEntry(1, 2), origin.getY() },
					{ rotationScaleMatrix.getEntry(2, 0),
								rotationScaleMatrix.getEntry(2, 1),
								rotationScaleMatrix.getEntry(2, 2), origin.getZ() },
					{ 0.0, 0.0, 0.0, 1.0 } });
	}

	public TransformationMatrix inverse() {
		return new TransformationMatrix(
				MatrixUtils.inverse(this.getMatrixWithTranslate()));
	}

	public String toString() {
		return "[" + this.getLine() + "]";
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((this.origin == null) ? 0 : this.origin.hashCode());
		if (this.rotationScaleMatrix == null || this.rotationScaleMatrix.getData() == null) {
			result = prime * result;
		} else {
			double[][] data = this.rotationScaleMatrix.getData();
			for (double[] row : data) {
				for (double d : row) {
					long temp;
					temp = Double.doubleToLongBits(d);
					result = prime * result + (int) (temp ^ (temp >>> 32));
				}
			}
		}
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
		TransformationMatrix other = (TransformationMatrix) obj;
		if (this.origin == null) {
			if (other.origin != null) {
				return false;
			}
		} else if (!this.origin.equals(other.origin)) {
			return false;
		}
		if (this.rotationScaleMatrix == null) {
			if (other.rotationScaleMatrix != null) {
				return false;
			}
		} else {
			if (other.rotationScaleMatrix == null) {
				return false;
			}
			double[][] thisData = this.rotationScaleMatrix.getData();
			double[][] thatData = other.rotationScaleMatrix.getData();
			if (thisData == null && thatData == null) {
				; // equal, move to other checks
			} else if (thisData == null || thatData == null) {
				return false;
			} else {
				int thisSize = thisData.length;
				int thatSize = thatData.length;

				if (thisSize != thatSize) {
					return false;
				}
				for (int i = 0; i < thisSize; i++) {
					double[] thisRow = thisData[i];
					double[] thatRow = thatData[i];

					if (thisRow == null && thatRow == null) {
						; // equal; move to other checks
					} else if (thisRow == null || thatRow == null) {
						return false;
					} else {
						int thisRowSize = thisRow.length;
						int thatRowSize = thatRow.length;

						if (thisRowSize != thatRowSize) {
							return false;
						}

						for (int j = 0; j < thisRowSize; j++) {
							if (!Precision.equals(thisRow[j], thatRow[j], .0001)) {
								return false;
							}
						}
					}
				}
			}
		}
		return true;
	}

}
