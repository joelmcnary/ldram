/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2009 Joel McNary
 */
package org.ldram.common.ldraw.graphics;

import org.apache.commons.math3.util.Precision;
import org.ldram.common.ldraw.util.LDrawFileWriter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RotationData {
	private double pitch;
	private double yaw;
	private double roll;

	public static RotationData copyOf(RotationData that) {
		if (that == null) {
			return null;
		} else {
			return that.createCopy();
		}
	}

	public RotationData(double aPitch, double aYaw, double aRoll) {
		pitch = aPitch;
		yaw = aYaw;
		roll = aRoll;
	}

	public RotationData() {
		this(0.0, 0.0, 0.0);
	}

	public RotationData(RotationData that) {
		this(that.pitch, that.yaw, that.roll);
	}

	public String toString() {
		StringBuffer aBuffer = new StringBuffer("@{");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(pitch, 5) + ", ");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(yaw, 5) + ", ");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(roll, 5) + "}");
		return aBuffer.toString();
	}

	/*
	 * (non-Javadoc)
	 * @see java.lang.Object#clone()
	 */
	public RotationData createCopy() {
		return new RotationData(this);
	}

	public RotationData normalize() {
		pitch = this.normalize(pitch);
		yaw = this.normalize(yaw);
		roll = this.normalize(roll);
		return this;
	}

	private double normalize(double degrees) {
		boolean negative = degrees < 0;
		return Math.abs(degrees) % 360 * (negative ? -1 : 1);

	}

	public boolean changeYaw() {
		return this.normalize(this.yaw) != 0.0;
	}

	public boolean changePitch() {
		return this.normalize(this.pitch) != 0.0;
	}

	public boolean changeRoll() {
		return this.normalize(this.roll) != 0.0;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		long temp;
		temp = Double.doubleToLongBits(this.pitch);
		result = prime * result + (int) (temp ^ (temp >>> 32));
		temp = Double.doubleToLongBits(this.roll);
		result = prime * result + (int) (temp ^ (temp >>> 32));
		temp = Double.doubleToLongBits(this.yaw);
		result = prime * result + (int) (temp ^ (temp >>> 32));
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
		RotationData other = (RotationData) obj;
		if (!Precision.equals(this.pitch, other.pitch, .0001)) {
			return false;
		}
		if (!Precision.equals(this.roll, other.roll, .0001)) {
			return false;
		}
		if (!Precision.equals(this.yaw, other.yaw, .0001)) {
			return false;
		}
		return true;
	}

}
