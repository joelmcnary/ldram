/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.graphics;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.math3.util.Precision;
import org.ldram.common.ldraw.util.LDrawFileWriter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ThreeDPoint {

	public static ThreeDPoint copyOf(ThreeDPoint that) {
		if (that == null) {
			return null;
		} else {
			return that.createCopy();
		}
	}

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++ MEMBER VARIABLES ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	protected double x;

	protected double y;

	protected double z;

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * +++++++++++ GET METHODS ++++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	public ThreeDPoint() {
		this(0.0, 0.0, 0.0);
	}

	public ThreeDPoint(ThreeDPoint that) {
		this.x = that.x;
		this.y = that.y;
		this.z = that.z;
	}

	public ThreeDPoint(double x2, double y2, double z2) {
		super();
		x = x2;
		y = y2;
		z = z2;
	}

	public String getLine() {
		StringBuffer aBuffer = new StringBuffer("");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(x, 5) + " ");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(y, 5) + " ");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(z, 5));
		return aBuffer.toString();
	}

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * +++++++++ RELATION METHODS ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++++ OTHER METHODS +++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	public ThreeDPoint createCopy() {
		return new ThreeDPoint(this);
	}

	/*
	 * (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuffer aBuffer = new StringBuffer("!{");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(x, 5) + ", ");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(y, 5) + ", ");
		aBuffer.append(LDrawFileWriter.doubleToPlaces(z, 5) + "}");
		return aBuffer.toString();
	}

	public static ThreeDPoint fromString(String parameterWithValue) {
		ThreeDPoint point = null;
		if (!StringUtils.isBlank(parameterWithValue)) {
			if (parameterWithValue.startsWith("!{") && parameterWithValue.endsWith("}")) {
				parameterWithValue = parameterWithValue.substring(2, parameterWithValue.length() - 1).trim();
				if (!StringUtils.isBlank(parameterWithValue)) {
					String[] values = parameterWithValue.split(",");
					if (values.length == 3) {
						double x = Double.parseDouble(values[0].trim());
						double y = Double.parseDouble(values[1].trim());
						double z = Double.parseDouble(values[2].trim());
						point = new ThreeDPoint(x, y, z);
					}
				}
			}
		}
		return point;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		long temp;
		temp = Double.doubleToLongBits(this.x);
		result = prime * result + (int) (temp ^ (temp >>> 32));
		temp = Double.doubleToLongBits(this.y);
		result = prime * result + (int) (temp ^ (temp >>> 32));
		temp = Double.doubleToLongBits(this.z);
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
		ThreeDPoint other = (ThreeDPoint) obj;
		if (!Precision.equals(this.x, other.x, .0001)) {
			return false;
		}
		if (!Precision.equals(this.y, other.y, .0001)) {
			return false;
		}
		if (!Precision.equals(this.z, other.z, .0001)) {
			return false;
		}
		return true;
	}
}
