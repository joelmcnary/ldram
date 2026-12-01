/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.desktop;

import java.io.File;

import org.apache.commons.io.FilenameUtils;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LDRAMParameters {

	private File renderedFrameDirectory;
	private File movieFile;
	private Long startRenderFrame;
	private Long endRenderFrame;

	private boolean keepIntermediate;

	private Long skipFrames = Long.valueOf(1);
	private boolean imageMode;
	private boolean remoteRender;
	private File audioTrack;

	private File script;
	private double framesPerSecond = 30;
	private File lDRAMFrameDirectory;
	private File remoteRendererMonitorLocation;
	private int imageWidth = 1920;
	private int imageHeight = 1080;
	private String floorType = "g";
	private String seamWidth = "0.5";
	private String quality = "2";
	private String backgroundColor = "0.3,0.8,1";

	public void setSkipFrames(Long skipFrames) {
		if (skipFrames == null) {
			skipFrames = 1L;
		}
		this.skipFrames = skipFrames;
	}

	public String getBaseFileName() {
		return FilenameUtils.getBaseName(this.getScript().getName());
	}

}
