/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file;

import org.ldram.common.ldraw.util.LDrawFileReader;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Comment extends LDrawFileLine {

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++ MEMBER VARIABLES ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result
				+ ((this.comment == null) ? 0 : this.comment.hashCode());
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
		Comment other = (Comment) obj;
		if (this.comment == null) {
			if (other.comment != null) {
				return false;
			}
		} else if (!this.comment.equals(other.comment)) {
			return false;
		}
		return true;
	}

	protected java.lang.String comment;

	@Override
	public String getLine() {
		return (comment == null || comment.length() == 0) ? this.getLineHeader() : this.getLineHeader() + " " + comment;
	}

	@Override
	public void readFromLine(String[] line) {
		this.readLineHeader(line);
		this.setComment(LDrawFileReader.restOfLine(line, 1));
	}

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++++ OTHER METHODS +++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	@Override
	public Comment createCopy() {
		Comment that = new Comment();
		this.fillCopy(that);
		return that;
	}

	protected void fillCopy(Comment that) {
		super.fillCopy(that);
		that.setComment(this.getComment());
	}
}
