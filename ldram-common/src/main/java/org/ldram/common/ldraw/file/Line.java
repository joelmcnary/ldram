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
public class Line extends LDrawColorFileLine {

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++ MEMBER VARIABLES ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	// Start Point
	protected ThreeDPoint point1;

	// End Point
	protected ThreeDPoint point2;

	@Override
	public String getLine() {
		StringBuffer buffer = new StringBuffer(this.getLineHeader());
		buffer.append(" " + point1.getLine());
		buffer.append(" " + point2.getLine());
		return buffer.toString();
	}

	@Override
	public void readFromLine(String[] line) {
		this.readLineHeader(line);
		this.setPoint1(LDrawFileReader.readPoint(line, 2));
		this.setPoint2(LDrawFileReader.readPoint(line, 5));
	}

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * +++++++++ RELATION METHODS ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++++ OTHER METHODS +++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	@Override
	public Line createCopy() {
		Line that = new Line();
		this.fillCopy(that);
		return that;
	}

	protected void fillCopy(Line that) {
		super.fillCopy(that);
		that.setPoint1(this.getPoint1().createCopy());
		that.setPoint2(this.getPoint2().createCopy());
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result
				+ ((this.point1 == null) ? 0 : this.point1.hashCode());
		result = prime * result
				+ ((this.point2 == null) ? 0 : this.point2.hashCode());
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
		Line other = (Line) obj;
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
		return true;
	}
}
