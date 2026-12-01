/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file;

import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.util.LDrawFileReader;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Quadrilateral extends LDrawColorFileLine {

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++ MEMBER VARIABLES ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	protected ThreeDPoint point1;

	protected ThreeDPoint point2;

	protected ThreeDPoint point3;

	protected ThreeDPoint point4;

	@Override
	public String getLine() {
		StringBuffer buffer = new StringBuffer(this.getLineHeader());
		buffer.append(" " + point1.getLine());
		buffer.append(" " + point2.getLine());
		buffer.append(" " + point3.getLine());
		buffer.append(" " + point4.getLine());
		return buffer.toString();
	}

	@Override
	public void readFromLine(String[] line) {
		this.readLineHeader(line);
		this.setPoint1(LDrawFileReader.readPoint(line, 2));
		this.setPoint2(LDrawFileReader.readPoint(line, 5));
		this.setPoint3(LDrawFileReader.readPoint(line, 8));
		this.setPoint4(LDrawFileReader.readPoint(line, 11));
	}

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * +++++++++ RELATION METHODS ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++++ OTHER METHODS +++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	@Override
	public Quadrilateral createCopy() {
		Quadrilateral that = new Quadrilateral();
		this.fillCopy(that);
		return that;
	}

	protected void fillCopy(Quadrilateral that) {
		super.fillCopy(that);
		that.setPoint1(ThreeDPoint.copyOf(this.getPoint1()));
		that.setPoint2(ThreeDPoint.copyOf(this.getPoint2()));
		that.setPoint3(ThreeDPoint.copyOf(this.getPoint3()));
		that.setPoint4(ThreeDPoint.copyOf(this.getPoint4()));
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result
				+ ((this.point1 == null) ? 0 : this.point1.hashCode());
		result = prime * result
				+ ((this.point2 == null) ? 0 : this.point2.hashCode());
		result = prime * result
				+ ((this.point3 == null) ? 0 : this.point3.hashCode());
		result = prime * result
				+ ((this.point4 == null) ? 0 : this.point4.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!super.equals(obj)) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		Quadrilateral other = (Quadrilateral) obj;
		if (this.point1 == null) {
			if (other.point1 != null) {
				return false;
			}
		} else if (!this.point1.equals(other.point1)) {
			return false;
		}
		if (this.point2 == null) {
			if (other.point2 != null) {
				return false;
			}
		} else if (!this.point2.equals(other.point2)) {
			return false;
		}
		if (this.point3 == null) {
			if (other.point3 != null) {
				return false;
			}
		} else if (!this.point3.equals(other.point3)) {
			return false;
		}
		if (this.point4 == null) {
			if (other.point4 != null) {
				return false;
			}
		} else if (!this.point4.equals(other.point4)) {
			return false;
		}
		return true;
	}
}
