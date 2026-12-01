/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.common.ldram.file;

import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.util.LDrawLineType;

import lombok.Getter;

@Getter
public class ActorPlaceHolder extends LDrawFileLine {

	private String actorId;
	private String actorName;

	public ActorPlaceHolder(String anInitialName, String nc) {
		actorId = nc;
		actorName = anInitialName;
	}

	@Override
	public String getLine() {
		return ""; // no-op
	}

	@Override
	public void readFromLine(String[] line) {
		; // no-op
	}

	@Override
	public LDrawLineType getLineType() {
		return LDrawLineType.COMMENT;
	}

	@Override
	public ActorPlaceHolder createCopy() {
		return new ActorPlaceHolder(this.actorName, this.actorId);
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + ((this.actorName == null) ? 0
				: this.actorName.hashCode());
		result = prime * result + ((this.actorId == null) ? 0
				: this.actorId.hashCode());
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
		ActorPlaceHolder other = (ActorPlaceHolder) obj;
		if (this.actorName == null) {
			if (other.actorName != null) {
				return false;
			}
		} else if (!this.actorName
				.equals(other.actorName)) {
			return false;
		}
		if (this.actorId == null) {
			if (other.actorId != null) {
				return false;
			}
		} else if (!this.actorId.equals(other.actorId)) {
			return false;
		}
		return true;
	}
}
