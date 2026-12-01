/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.common.ldram.file;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.ldraw.util.LDrawLineType;

import lombok.Getter;
import lombok.Setter;

public class ActorLine extends Comment {
	private static final String ROTATION_POINT = "ROTATION_POINT";
	private static final String ISA = "ISA";
	private static final String START = "START";
	private static final String RELATIVE_MATRIX = "RELATIVE_MATRIX";
	private static final String ALPHA = "ALPHA";

	@Getter
	@Setter
	private String actorName;
	@Getter
	@Setter
	private boolean isMultiLined;

	@Getter
	@Setter
	private java.util.List<String> isaList = new java.util.ArrayList<String>();

	@Getter
	@Setter
	private ThreeDPoint rotationPoint;

	@Getter
	@Setter
	private TransformationMatrix relativeMatrix;

	@Getter
	@Setter
	private int alpha;

	private ActorLine() {
		super();
	}

	public ActorLine(String comment) {
		this.setLineType(LDrawLineType.COMMENT);
		if (comment != null) {
			Map<String, String> parameters = this.parseParameters(comment, new String[] {
						SceneExtensionHandler.NAME,
						ROTATION_POINT,
						ISA,
						RELATIVE_MATRIX,
						ALPHA,
						START
			});

			actorName = this.getParameterWithValue(SceneExtensionHandler.NAME, parameters);
			rotationPoint = this.parseRotation(this.getParameterWithValue(ROTATION_POINT, parameters));
			alpha = this.parseAlpha(this.getParameterWithValue(ALPHA, parameters));
			isaList = this.parseList(this.getParameterWithValue(ISA, parameters));
			isMultiLined = this.parameterExists(START, parameters);
		}
	}

	public ActorLine createCopy() {
		ActorLine that = new ActorLine();
		this.fillCopy(that);
		return that;
	}

	protected void fillCopy(ActorLine that) {
		super.fillCopy(that);
		that.setActorName(this.getActorName());
		that.setMultiLined(this.isMultiLined());
		that.setIsaList(new ArrayList<>());
		that.getIsaList().addAll(this.getIsaList());
		that.setRotationPoint(ThreeDPoint.copyOf(this.getRotationPoint()));
		that.setRelativeMatrix(TransformationMatrix.copyOf(this.getRelativeMatrix()));
		that.setAlpha(this.getAlpha());

	}

	private int parseAlpha(String parameterValue) {
		if (parameterValue == null || parameterValue.isBlank()) {
			return 255;
		}
		return Integer.parseInt(parameterValue.trim());
	}

	// This works because there are no parameters such that one parameter name
	// also starts another parameter name (eg "START" and "START_POINT")
	private Map<String, String> parseParameters(String comment, String[] parameterNames) {
		List<Integer> parameterStartIndicies = new ArrayList<Integer>();
		for (String parameterName : parameterNames) {
			int index = comment.indexOf(parameterName);
			if (index >= 0) {
				parameterStartIndicies.add(index);
			}
		}
		java.util.Collections.sort(parameterStartIndicies);
		List<String> rawParameters = new ArrayList<String>();
		for (int index = 0; index < parameterStartIndicies.size(); index++) {
			int startIndex = parameterStartIndicies.get(index);
			if (index < parameterStartIndicies.size() - 1) {
				int endIndex = parameterStartIndicies.get(index + 1);
				rawParameters.add(comment.substring(startIndex, endIndex).trim());
			} else {
				rawParameters.add(comment.substring(startIndex).trim());
			}
		}
		Map<String, String> parsedParameters = new HashMap<String, String>();
		for (String rawParameter : rawParameters) {
			for (String parameterName : parameterNames) {
				if (rawParameter.startsWith(parameterName)) {
					if (rawParameter.trim().equals(parameterName)) {
						parsedParameters.put(parameterName, "");
					} else {
						String paramValue = rawParameter.substring(parameterName.length()).trim();
						if (paramValue.startsWith(":") && paramValue.length() == 1) {
							parsedParameters.put(parameterName, "");
						} else if (paramValue.startsWith(":")) {
							parsedParameters.put(parameterName, paramValue.substring(1).trim());
						} else {
							parsedParameters.put(parameterName, paramValue.trim());
						}
					}
				}
			}
		}
		return parsedParameters;
	}

	private ThreeDPoint parseRotation(String parameterWithValue) {
		return ThreeDPoint.fromString(parameterWithValue);
	}

	private List<String> parseList(String parameterWithValue) {
		List<String> valuesList = new ArrayList<String>();
		if (!StringUtils.isBlank(parameterWithValue)) {
			String[] values = parameterWithValue.split(",");
			for (String value : values) {
				valuesList.add(value.trim());
			}
		}
		return valuesList;
	}

	private boolean parameterExists(String name, Map<String, String> parameters) {
		return parameters.containsKey(name);
	}

	private String getParameterWithValue(String name, Map<String, String> parameters) {
		return parameters.get(name);
	}

	/*
	 * (non-Javadoc)
	 * @see jam.hobbies.ldraw.file.Comment#getLine()
	 */
	@Override
	public String getLine() {
		return this.getLineHeader() + " " + SceneExtensionHandler.LDRAM + " " + SceneExtensionHandler.NAME + " "
				+ this.getActorName() + " " + RELATIVE_MATRIX + " " + this.relativeMatrix.getLine() + " " + ALPHA + " "
				+ this.alpha;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + this.alpha;
		result = prime * result + ((this.actorName == null) ? 0
				: this.actorName.hashCode());
		result = prime * result + (this.isMultiLined ? 1231 : 1237);
		result = prime * result
				+ ((this.isaList == null) ? 0 : this.isaList.hashCode());
		result = prime * result + ((this.relativeMatrix == null) ? 0
				: this.relativeMatrix.hashCode());
		result = prime * result + ((this.rotationPoint == null) ? 0
				: this.rotationPoint.hashCode());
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
		ActorLine other = (ActorLine) obj;
		if (this.alpha != other.alpha) {
			return false;
		}
		if (this.actorName == null) {
			if (other.actorName != null) {
				return false;
			}
		} else if (!this.actorName.equals(other.actorName)) {
			return false;
		}
		if (this.isMultiLined != other.isMultiLined) {
			return false;
		}
		if (this.isaList == null) {
			if (other.isaList != null) {
				return false;
			}
		} else if (!this.isaList.equals(other.isaList)) {
			return false;
		}
		if (this.relativeMatrix == null) {
			if (other.relativeMatrix != null) {
				return false;
			}
		} else if (!this.relativeMatrix.equals(other.relativeMatrix)) {
			return false;
		}
		if (this.rotationPoint == null) {
			if (other.rotationPoint != null) {
				return false;
			}
		} else if (!this.rotationPoint.equals(other.rotationPoint)) {
			return false;
		}
		return true;
	}

}
