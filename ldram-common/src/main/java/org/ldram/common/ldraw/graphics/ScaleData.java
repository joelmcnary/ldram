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
public class ScaleData {
	private double xScale;
	private double yScale;
	private double zScale;

	public static ScaleData copyOf(ScaleData that) {
		if (that == null) {
			return null;
		} else {
			return that.createCopy();
		}
	}

	public ScaleData() {
		this(1, 1, 1);
	}

	public ScaleData(double scaleX, double scaleY, double scaleZ) {
		xScale = scaleX;
		yScale = scaleY;
		zScale = scaleZ;
	}

	public ScaleData(ScaleData that) {
		this(that.xScale, that.yScale, that.zScale);
	}

	@Override
	public String toString() {
		StringBuffer aBuffer = new StringBuffer("${");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(xScale, 5) + ", ");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(yScale, 5) + ", ");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(zScale, 5) + "}");
		return aBuffer.toString();
	}

	/*
	 * (non-Javadoc)
	 * @see java.lang.Object#clone()
	 */
	public ScaleData createCopy() {
		return new ScaleData(this);
	}

	public boolean changeX() {
		return xScale != 1.0;
	}

	public boolean changeY() {
		return yScale != 1.0;
	}

	public boolean changeZ() {
		return zScale != 1.0;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		long temp;
		temp = Double.doubleToLongBits(this.xScale);
		result = prime * result + (int) (temp ^ (temp >>> 32));
		temp = Double.doubleToLongBits(this.yScale);
		result = prime * result + (int) (temp ^ (temp >>> 32));
		temp = Double.doubleToLongBits(this.zScale);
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
		ScaleData other = (ScaleData) obj;
		if (!Precision.equals(this.xScale, other.xScale, .0001)) {
			return false;
		}
		if (!Precision.equals(this.yScale, other.yScale, .0001)) {
			return false;
		}
		if (!Precision.equals(this.zScale, other.zScale, .0001)) {
			return false;
		}
		return true;
	}

}
