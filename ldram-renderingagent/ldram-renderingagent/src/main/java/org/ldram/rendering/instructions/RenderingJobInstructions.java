/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.rendering.instructions;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RenderingJobInstructions {

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++ MEMBER VARIABLES ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	protected java.lang.String inputFileName;

	protected java.lang.String tempPovFile;

	protected java.lang.String povOutputFile;

	protected java.lang.String outputImageFile;

	protected java.lang.String cameraCommands;

	protected java.lang.String renderingType;

	protected int imageHeight = 1080;

	protected int imageWidth = 1920;

	protected String floorType = "g";
	protected String seamWidth = "0.5";
	protected String quality = "3";
	protected String backgroundColor = "0.3,0.8,1";

}
