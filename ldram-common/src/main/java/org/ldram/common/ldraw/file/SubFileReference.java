/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file;

import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.ldraw.util.LDrawFileReader;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubFileReference extends LDrawColorFileLine {

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++ MEMBER VARIABLES ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	protected TransformationMatrix transformationMatrix;

	protected String subFileName;

	@Override
	public String getLine() {
		return this.getLineHeader() + " " + this.getTransformationMatrix().getLine() + " " + this.getSubFileName();
	}

	@Override
	public void readFromLine(String[] line) {
		this.readLineHeader(line);
		this.setTransformationMatrix(LDrawFileReader.readTranformationMatrix(line, 2));
		this.setSubFileName(LDrawFileReader.restOfLine(line, 14));
	}

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * +++++++++ RELATION METHODS ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++++ OTHER METHODS +++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	@Override
	public SubFileReference createCopy() {
		SubFileReference that = new SubFileReference();
		this.fillCopy(that);
		return that;
	}

	protected void fillCopy(SubFileReference that) {
		super.fillCopy(that);
		that.setSubFileName(this.getSubFileName());
		that.setTransformationMatrix(TransformationMatrix.copyOf(this.getTransformationMatrix()));
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + ((this.subFileName == null) ? 0
				: this.subFileName.hashCode());
		result = prime * result + ((this.transformationMatrix == null) ? 0
				: this.transformationMatrix.hashCode());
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
		SubFileReference other = (SubFileReference) obj;
		if (this.subFileName == null) {
			if (other.subFileName != null) {
				return false;
			}
		} else if (!this.subFileName.equals(other.subFileName)) {
			return false;
		}
		if (this.transformationMatrix == null) {
			if (other.transformationMatrix != null) {
				return false;
			}
		} else if (!this.transformationMatrix
				.equals(other.transformationMatrix)) {
			return false;
		}
		return true;
	}
}
