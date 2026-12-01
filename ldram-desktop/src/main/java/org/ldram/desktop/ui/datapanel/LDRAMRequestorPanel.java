/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop.ui.datapanel;

import java.awt.Dimension;
import java.io.OutputStream;

import org.ldram.desktop.ui.util.ApplicationData;
import org.ldram.desktop.ui.util.TextAreaOutputStream;

public class LDRAMRequestorPanel extends LDRAMParametersPanel {

	private TextAreaOutputStream outputStream;

	public LDRAMRequestorPanel(ApplicationData applicationData) {
		super(applicationData);
	}

	private static final long serialVersionUID = 929670391950806274L;

	@Override
	protected void initGUI() {
		super.initGUI();
		this.setPreferredSize(new Dimension(720, 560));
		this.audioTrackControl.setLabel("Audio Track");
		this.audioTrackControl.setTitle("Audio Track");
		this.audioTrackControl.setFileTypes("Audio Files (*.wav, *.mp3, *.ogg)|.mp3,.wav,.ogg");

		this.ldramFrameDirectoryControl.setLabel("Generated LDRAM Frame Directory (.mpd files)");
		this.ldramFrameDirectoryControl.setTitle("Generated LDRAM Frame Directory (.mpd files)");

		this.remoteRendererMonitorLocationControl.setLabel("Remote Render Monitored Directory");
		this.remoteRendererMonitorLocationControl.setTitle("Remote Render Monitored Directory");

		this.movieFileControl.setLabel("Output Movie File");
		this.movieFileControl.setTitle("Output Movie File");

		this.renderedFrameDirectoryControl.setLabel("Generated LDRAM Frame Image Directory (.png files)");
		this.renderedFrameDirectoryControl.setTitle("Generated LDRAM Frame Image Directory (.png files)");

		this.scriptControl.setLabel("Input Script File");
		this.scriptControl.setTitle("Input Script File");
		this.scriptControl.setFileTypes("LDRAM Files (*.ldram)|.ldram");

	}

	public OutputStream getTextAreaOutputStream() {
		if (this.outputStream == null) {
			outputStream = new TextAreaOutputStream(this.outputTextArea);
		}
		return outputStream;
	}

}
