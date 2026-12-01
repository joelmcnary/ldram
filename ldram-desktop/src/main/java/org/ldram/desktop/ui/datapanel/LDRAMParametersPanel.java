/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop.ui.datapanel;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JPanel;
import javax.swing.event.UndoableEditEvent;
import javax.swing.event.UndoableEditListener;

import org.ldram.desktop.LDRAMParameters;
import org.ldram.desktop.ui.util.ApplicationData;
import org.ldram.desktop.ui.util.DataPanel;
import org.ldram.desktop.ui.util.VerticalScrollOnlyPanel;

public class LDRAMParametersPanel extends JPanel implements DataPanel<LDRAMParameters> {

	private static final long serialVersionUID = 9022126803771501749L;

	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++++ MEMBER VARIABLES ++++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	protected transient ApplicationData applicationData;
	protected transient UndoableEditListener undoListener;
	protected transient boolean systemSet;
	protected transient LDRAMParameters panelData;

	//
	// Script fields
	//
	protected org.ldram.desktop.ui.control.FileBrowser scriptControl;
	//
	// Audio Track fields
	//
	protected org.ldram.desktop.ui.control.FileBrowser audioTrackControl;
	//
	// Movie File fields
	//
	protected org.ldram.desktop.ui.control.FileBrowser movieFileControl;
	//
	// Image Mode fields
	//
	protected javax.swing.JCheckBox imageModeCheckBox;
	//
	// LDRAM Frame Directory fields
	//
	protected org.ldram.desktop.ui.control.DirectoryBrowser ldramFrameDirectoryControl;
	//
	// Rendered Frame Directory fields
	//
	protected org.ldram.desktop.ui.control.DirectoryBrowser renderedFrameDirectoryControl;
	//
	// Keep Intermediate fields
	//
	protected javax.swing.JCheckBox keepIntermediateCheckBox;
	//
	// Remote Renderer Monitor Location fields
	//
	protected org.ldram.desktop.ui.control.DirectoryBrowser remoteRendererMonitorLocationControl;
	//
	// Remote Render fields
	//
	protected javax.swing.JCheckBox remoteRenderCheckBox;
	//
	// Start Render Frame fields
	//
	protected javax.swing.JTextField startRenderFrameTextField;
	protected javax.swing.JLabel startRenderFrameLabel;
	//
	// End Render Frame fields
	//
	protected javax.swing.JTextField endRenderFrameTextField;
	protected javax.swing.JLabel endRenderFrameLabel;
	//
	// Skip Frames fields
	//
	protected javax.swing.JTextField skipFramesTextField;
	protected javax.swing.JLabel skipFramesLabel;
	//
	// Frames Per Second fields
	//
	protected javax.swing.JTextField framesPerSecondTextField;
	protected javax.swing.JLabel framesPerSecondLabel;
	//
	// Image Width fields
	//
	protected javax.swing.JTextField imageWidthTextField;
	protected javax.swing.JLabel imageWidthLabel;
	//
	// Image Height fields
	//
	protected javax.swing.JTextField imageHeightTextField;
	protected javax.swing.JLabel imageHeightLabel;
	//
	// Floor Type fields
	//
	protected javax.swing.JTextField floorTypeTextField;
	protected javax.swing.JLabel floorTypeLabel;
	//
	// Seam Width fields
	//
	protected javax.swing.JTextField seamWidthTextField;
	protected javax.swing.JLabel seamWidthLabel;
	//
	// Quality fields
	//
	protected javax.swing.JTextField qualityTextField;
	protected javax.swing.JLabel qualityLabel;
	//
	// Output fields
	//
	protected javax.swing.JScrollPane outputTextAreaScrollPane;
	protected javax.swing.JTextArea outputTextArea;
	// * ++++++++++++++++++++++++++++++++++++ * //
	// * ++++++ CONSTRUCTION METHODS ++++++ * //
	// * ++++++++++++++++++++++++++++++++++++ * //

	/**
	 * Creates new form LDRAMParametersPane
	 */
	public LDRAMParametersPanel(ApplicationData applicationData) {
		this.applicationData = applicationData;
		initGUI();
	}

	/**
	 * This method is called from within the constructor to initialize the form.
	 */
	protected void initGUI() {
		try {
			this.setLayout(new GridBagLayout());
			this.undoListener = new UndoableEditListener() {
				public void undoableEditHappened(UndoableEditEvent e) {
					if (LDRAMParametersPanel.this.applicationData != null &&
							LDRAMParametersPanel.this.applicationData.getUndoManager() != null &&
							!LDRAMParametersPanel.this.systemSet) {
						LDRAMParametersPanel.this.applicationData.getUndoManager().addEdit(e.getEdit());
					}
				}
			};

			{
				javax.swing.JTabbedPane tabbedPane = new javax.swing.JTabbedPane();
				tabbedPane.setTabLayoutPolicy(javax.swing.JTabbedPane.SCROLL_TAB_LAYOUT);
				this.add(tabbedPane,
						new GridBagConstraints(
								1,
								1,
								1,
								1,
								1.0,
								1.0,
								GridBagConstraints.CENTER,
								GridBagConstraints.BOTH,
								new Insets(0, 0, 0, 0),
								0,
								0));
				{
					VerticalScrollOnlyPanel ioControlPanel = this.buildIoControlPanel();
					javax.swing.JComponent toAdd = ioControlPanel;
					javax.swing.JScrollPane scrollPane = ioControlPanel.getParentScrollPane();
					if (scrollPane != null) {
						toAdd = scrollPane;
					}
					tabbedPane.addTab("IO Control", toAdd);
				}
				{
					VerticalScrollOnlyPanel intermediateFilesPanel = this.buildIntermediateFilesPanel();
					javax.swing.JComponent toAdd = intermediateFilesPanel;
					javax.swing.JScrollPane scrollPane = intermediateFilesPanel.getParentScrollPane();
					if (scrollPane != null) {
						toAdd = scrollPane;
					}
					tabbedPane.addTab("Intermediate Files", toAdd);
				}
				{
					VerticalScrollOnlyPanel movieControlPanel = this.buildMovieControlPanel();
					javax.swing.JComponent toAdd = movieControlPanel;
					javax.swing.JScrollPane scrollPane = movieControlPanel.getParentScrollPane();
					if (scrollPane != null) {
						toAdd = scrollPane;
					}
					tabbedPane.addTab("Movie Control", toAdd);
				}
				{
					VerticalScrollOnlyPanel processLogPanel = this.buildProcessLogPanel();
					javax.swing.JComponent toAdd = processLogPanel;
					javax.swing.JScrollPane scrollPane = processLogPanel.getParentScrollPane();
					if (scrollPane != null) {
						toAdd = scrollPane;
					}
					tabbedPane.addTab("Process Log", toAdd);
				}
			}
			// Add listeners to the controls and perform initial setEnabled.
			this.addListeners();
			this.setInitialState();
		} // End try
		catch (Exception e) {
			e.printStackTrace();
		}
		return;
	} // End Method

	protected void addListeners() {
		; // no-op; overridden by child classes;
	}

	protected void setInitialState() {
		; // no-op; overridden by child classes;
	}

	protected VerticalScrollOnlyPanel buildIoControlPanel() {
		VerticalScrollOnlyPanel ioControlPanel = new VerticalScrollOnlyPanel();
		ioControlPanel.setLayout(new GridBagLayout());
		javax.swing.JScrollPane ioControlPanelScrollPane = new javax.swing.JScrollPane();
		ioControlPanelScrollPane.setViewportView(ioControlPanel);
		ioControlPanel.setParentScrollPane(ioControlPanelScrollPane);
		{
			scriptControl = new org.ldram.desktop.ui.control.FileBrowser(this.applicationData);
			ioControlPanel.add(scriptControl,
					new GridBagConstraints(
							1,
							1,
							1,
							1,
							1.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			audioTrackControl = new org.ldram.desktop.ui.control.FileBrowser(this.applicationData);
			ioControlPanel.add(audioTrackControl,
					new GridBagConstraints(
							1,
							2,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			movieFileControl = new org.ldram.desktop.ui.control.FileBrowser(this.applicationData);
			ioControlPanel.add(movieFileControl,
					new GridBagConstraints(
							1,
							3,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			imageModeCheckBox = new javax.swing.JCheckBox();
			imageModeCheckBox.setText("Image Mode");
			ioControlPanel.add(imageModeCheckBox,
					new GridBagConstraints(
							1,
							4,
							1,
							1,
							0.0,
							1.0,
							GridBagConstraints.PAGE_START,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 10, 5),
							0,
							0));
		}
		return ioControlPanel;
	} // End Method

	protected VerticalScrollOnlyPanel buildIntermediateFilesPanel() {
		VerticalScrollOnlyPanel intermediateFilesPanel = new VerticalScrollOnlyPanel();
		intermediateFilesPanel.setLayout(new GridBagLayout());
		javax.swing.JScrollPane intermediateFilesPanelScrollPane = new javax.swing.JScrollPane();
		intermediateFilesPanelScrollPane.setViewportView(intermediateFilesPanel);
		intermediateFilesPanel.setParentScrollPane(intermediateFilesPanelScrollPane);
		{
			ldramFrameDirectoryControl = new org.ldram.desktop.ui.control.DirectoryBrowser(this.applicationData);
			intermediateFilesPanel.add(ldramFrameDirectoryControl,
					new GridBagConstraints(
							1,
							1,
							1,
							1,
							1.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			renderedFrameDirectoryControl = new org.ldram.desktop.ui.control.DirectoryBrowser(this.applicationData);
			intermediateFilesPanel.add(renderedFrameDirectoryControl,
					new GridBagConstraints(
							1,
							2,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			keepIntermediateCheckBox = new javax.swing.JCheckBox();
			keepIntermediateCheckBox.setText("Keep Intermediate");
			intermediateFilesPanel.add(keepIntermediateCheckBox,
					new GridBagConstraints(
							1,
							3,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			remoteRendererMonitorLocationControl = new org.ldram.desktop.ui.control.DirectoryBrowser(this.applicationData);
			intermediateFilesPanel.add(remoteRendererMonitorLocationControl,
					new GridBagConstraints(
							1,
							4,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			remoteRenderCheckBox = new javax.swing.JCheckBox();
			remoteRenderCheckBox.setText("Remote Render");
			intermediateFilesPanel.add(remoteRenderCheckBox,
					new GridBagConstraints(
							1,
							5,
							1,
							1,
							0.0,
							1.0,
							GridBagConstraints.PAGE_START,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 10, 5),
							0,
							0));
		}
		return intermediateFilesPanel;
	} // End Method

	protected VerticalScrollOnlyPanel buildMovieControlPanel() {
		VerticalScrollOnlyPanel movieControlPanel = new VerticalScrollOnlyPanel();
		movieControlPanel.setLayout(new GridBagLayout());
		javax.swing.JScrollPane movieControlPanelScrollPane = new javax.swing.JScrollPane();
		movieControlPanelScrollPane.setViewportView(movieControlPanel);
		movieControlPanel.setParentScrollPane(movieControlPanelScrollPane);
		{
			startRenderFrameTextField = new javax.swing.JTextField();
			startRenderFrameTextField.getDocument().addUndoableEditListener(undoListener);
			movieControlPanel.add(startRenderFrameTextField,
					new GridBagConstraints(
							1,
							1,
							1,
							1,
							1.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			startRenderFrameLabel = new javax.swing.JLabel();
			movieControlPanel.add(startRenderFrameLabel, new GridBagConstraints(
					1,
					2,
					1,
					1,
					0.0,
					0.0,
					GridBagConstraints.PAGE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 5, 0, 5),
					0,
					0));
			startRenderFrameLabel.setText("Start Render Frame");
			startRenderFrameLabel.setFont(new java.awt.Font("Dialog", 0, 10));
			startRenderFrameLabel.setLabelFor(startRenderFrameTextField);
		}
		{
			endRenderFrameTextField = new javax.swing.JTextField();
			endRenderFrameTextField.getDocument().addUndoableEditListener(undoListener);
			movieControlPanel.add(endRenderFrameTextField,
					new GridBagConstraints(
							1,
							3,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			endRenderFrameLabel = new javax.swing.JLabel();
			movieControlPanel.add(endRenderFrameLabel, new GridBagConstraints(
					1,
					4,
					1,
					1,
					0.0,
					0.0,
					GridBagConstraints.PAGE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 5, 0, 5),
					0,
					0));
			endRenderFrameLabel.setText("End Render Frame");
			endRenderFrameLabel.setFont(new java.awt.Font("Dialog", 0, 10));
			endRenderFrameLabel.setLabelFor(endRenderFrameTextField);
		}
		{
			skipFramesTextField = new javax.swing.JTextField();
			skipFramesTextField.getDocument().addUndoableEditListener(undoListener);
			movieControlPanel.add(skipFramesTextField,
					new GridBagConstraints(
							1,
							5,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			skipFramesLabel = new javax.swing.JLabel();
			movieControlPanel.add(skipFramesLabel, new GridBagConstraints(
					1,
					6,
					1,
					1,
					0.0,
					0.0,
					GridBagConstraints.PAGE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 5, 0, 5),
					0,
					0));
			skipFramesLabel.setText("Skip Frames");
			skipFramesLabel.setFont(new java.awt.Font("Dialog", 0, 10));
			skipFramesLabel.setLabelFor(skipFramesTextField);
		}
		{
			framesPerSecondTextField = new javax.swing.JTextField();
			framesPerSecondTextField.getDocument().addUndoableEditListener(undoListener);
			movieControlPanel.add(framesPerSecondTextField,
					new GridBagConstraints(
							1,
							7,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			framesPerSecondLabel = new javax.swing.JLabel();
			movieControlPanel.add(framesPerSecondLabel, new GridBagConstraints(
					1,
					8,
					1,
					1,
					0.0,
					0.0,
					GridBagConstraints.PAGE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 5, 0, 5),
					0,
					0));
			framesPerSecondLabel.setText("Frames Per Second");
			framesPerSecondLabel.setFont(new java.awt.Font("Dialog", 0, 10));
			framesPerSecondLabel.setLabelFor(framesPerSecondTextField);
		}
		{
			imageWidthTextField = new javax.swing.JTextField();
			imageWidthTextField.getDocument().addUndoableEditListener(undoListener);
			movieControlPanel.add(imageWidthTextField,
					new GridBagConstraints(
							1,
							9,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			imageWidthLabel = new javax.swing.JLabel();
			movieControlPanel.add(imageWidthLabel, new GridBagConstraints(
					1,
					10,
					1,
					1,
					0.0,
					0.0,
					GridBagConstraints.PAGE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 5, 0, 5),
					0,
					0));
			imageWidthLabel.setText("Image Width");
			imageWidthLabel.setFont(new java.awt.Font("Dialog", 0, 10));
			imageWidthLabel.setLabelFor(imageWidthTextField);
		}
		{
			imageHeightTextField = new javax.swing.JTextField();
			imageHeightTextField.getDocument().addUndoableEditListener(undoListener);
			movieControlPanel.add(imageHeightTextField,
					new GridBagConstraints(
							1,
							11,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			imageHeightLabel = new javax.swing.JLabel();
			movieControlPanel.add(imageHeightLabel, new GridBagConstraints(
					1,
					12,
					1,
					1,
					0.0,
					0.0,
					GridBagConstraints.PAGE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 5, 0, 5),
					0,
					0));
			imageHeightLabel.setText("Image Height");
			imageHeightLabel.setFont(new java.awt.Font("Dialog", 0, 10));
			imageHeightLabel.setLabelFor(imageHeightTextField);
		}
		{
			floorTypeTextField = new javax.swing.JTextField();
			floorTypeTextField.getDocument().addUndoableEditListener(undoListener);
			movieControlPanel.add(floorTypeTextField,
					new GridBagConstraints(
							1,
							13,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			floorTypeLabel = new javax.swing.JLabel();
			movieControlPanel.add(floorTypeLabel, new GridBagConstraints(
					1,
					14,
					1,
					1,
					0.0,
					0.0,
					GridBagConstraints.PAGE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 5, 0, 5),
					0,
					0));
			floorTypeLabel.setText("Floor Type");
			floorTypeLabel.setFont(new java.awt.Font("Dialog", 0, 10));
			floorTypeLabel.setLabelFor(floorTypeTextField);
		}
		{
			seamWidthTextField = new javax.swing.JTextField();
			seamWidthTextField.getDocument().addUndoableEditListener(undoListener);
			movieControlPanel.add(seamWidthTextField,
					new GridBagConstraints(
							1,
							15,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			seamWidthLabel = new javax.swing.JLabel();
			movieControlPanel.add(seamWidthLabel, new GridBagConstraints(
					1,
					16,
					1,
					1,
					0.0,
					0.0,
					GridBagConstraints.PAGE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 5, 0, 5),
					0,
					0));
			seamWidthLabel.setText("Seam Width");
			seamWidthLabel.setFont(new java.awt.Font("Dialog", 0, 10));
			seamWidthLabel.setLabelFor(seamWidthTextField);
		}
		{
			qualityTextField = new javax.swing.JTextField();
			qualityTextField.getDocument().addUndoableEditListener(undoListener);
			movieControlPanel.add(qualityTextField,
					new GridBagConstraints(
							1,
							17,
							1,
							1,
							0.0,
							0.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.HORIZONTAL,
							new Insets(5, 5, 0, 5),
							0,
							0));
		}
		{
			qualityLabel = new javax.swing.JLabel();
			movieControlPanel.add(qualityLabel, new GridBagConstraints(
					1,
					18,
					1,
					1,
					0.0,
					1.0,
					GridBagConstraints.PAGE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 5, 10, 5),
					0,
					0));
			qualityLabel.setText("Quality");
			qualityLabel.setFont(new java.awt.Font("Dialog", 0, 10));
			qualityLabel.setLabelFor(qualityTextField);
		}
		return movieControlPanel;
	} // End Method

	protected VerticalScrollOnlyPanel buildProcessLogPanel() {
		VerticalScrollOnlyPanel processLogPanel = new VerticalScrollOnlyPanel();
		processLogPanel.setLayout(new GridBagLayout());
		javax.swing.JScrollPane processLogPanelScrollPane = new javax.swing.JScrollPane();
		processLogPanelScrollPane.setViewportView(processLogPanel);
		processLogPanel.setParentScrollPane(processLogPanelScrollPane);
		{
			outputTextAreaScrollPane = new javax.swing.JScrollPane();
			processLogPanel.add(outputTextAreaScrollPane,
					new GridBagConstraints(
							1,
							1,
							1,
							1,
							1.0,
							1.0,
							GridBagConstraints.CENTER,
							GridBagConstraints.BOTH,
							new Insets(5, 5, 10, 5),
							0,
							0));
			{
				outputTextArea = new javax.swing.JTextArea();
				outputTextArea.getDocument().addUndoableEditListener(undoListener);
				outputTextArea.setLineWrap(true);
				outputTextArea.setWrapStyleWord(true);
				outputTextAreaScrollPane.setViewportView(outputTextArea);
			}
		}
		return processLogPanel;
	} // End Method

	public void writeDataToWidgets(LDRAMParameters userData) {
		this.writeDataToIoControlPanel(userData);
		this.writeDataToIntermediateFilesPanel(userData);
		this.writeDataToMovieControlPanel(userData);
		this.writeDataToProcessLogPanel(userData);
		this.setInitialState();
	}

	protected void writeDataToIoControlPanel(LDRAMParameters userData) {
		{
			java.io.File controlData = userData.getScript();
			scriptControl.setData(controlData);
		}
		{
			java.io.File controlData = userData.getAudioTrack();
			audioTrackControl.setData(controlData);
		}
		{
			java.io.File controlData = userData.getMovieFile();
			movieFileControl.setData(controlData);
		}
		{
			imageModeCheckBox.setSelected(userData.isImageMode());
		}
	}

	protected void writeDataToIntermediateFilesPanel(LDRAMParameters userData) {
		{
			java.io.File controlData = userData.getLDRAMFrameDirectory();
			ldramFrameDirectoryControl.setData(controlData);
		}
		{
			java.io.File controlData = userData.getRenderedFrameDirectory();
			renderedFrameDirectoryControl.setData(controlData);
		}
		{
			keepIntermediateCheckBox.setSelected(userData.isKeepIntermediate());
		}
		{
			java.io.File controlData = userData.getRemoteRendererMonitorLocation();
			remoteRendererMonitorLocationControl.setData(controlData);
		}
		{
			remoteRenderCheckBox.setSelected(userData.isRemoteRender());
		}
	}

	protected void writeDataToMovieControlPanel(LDRAMParameters userData) {
		{
			String dataAsString = null;
			Long rawData = userData.getStartRenderFrame();
			if (rawData != null) {
				dataAsString = String.valueOf(rawData);
			}
			startRenderFrameTextField.setText(dataAsString);
		}
		{
			String dataAsString = null;
			Long rawData = userData.getEndRenderFrame();
			if (rawData != null) {
				dataAsString = String.valueOf(rawData);
			}
			endRenderFrameTextField.setText(dataAsString);
		}
		{
			String dataAsString = null;
			Long rawData = userData.getSkipFrames();
			if (rawData != null) {
				dataAsString = String.valueOf(rawData);
			}
			skipFramesTextField.setText(dataAsString);
		}
		{
			String dataAsString = null;
			double rawData = userData.getFramesPerSecond();
			dataAsString = String.valueOf(rawData);
			framesPerSecondTextField.setText(dataAsString);
		}
		{
			String dataAsString = null;
			int rawData = userData.getImageWidth();
			dataAsString = String.valueOf(rawData);
			imageWidthTextField.setText(dataAsString);
		}
		{
			String dataAsString = null;
			int rawData = userData.getImageHeight();
			dataAsString = String.valueOf(rawData);
			imageHeightTextField.setText(dataAsString);
		}
		{
			String dataAsString = null;
			dataAsString = userData.getFloorType();
			floorTypeTextField.setText(dataAsString);
		}
		{
			String dataAsString = null;
			dataAsString = userData.getSeamWidth();
			seamWidthTextField.setText(dataAsString);
		}
		{
			String dataAsString = null;
			dataAsString = userData.getQuality();
			qualityTextField.setText(dataAsString);
		}
	}

	protected void writeDataToProcessLogPanel(LDRAMParameters userData) {
	}

	public boolean readDataFromWidgets(LDRAMParameters userData) {
		boolean hasData = false;
		hasData = this.readDataFromIoControlPanel(userData) || hasData;
		hasData = this.readDataFromIntermediateFilesPanel(userData) || hasData;
		hasData = this.readDataFromMovieControlPanel(userData) || hasData;
		hasData = this.readDataFromProcessLogPanel(userData) || hasData;
		return hasData;
	}

	protected boolean readDataFromIoControlPanel(LDRAMParameters userData) {
		boolean hasData = false;
		{
			java.io.File controlData = scriptControl.getData();
			userData.setScript(controlData);
			hasData = hasData || controlData != null;
		}
		{
			java.io.File controlData = audioTrackControl.getData();
			userData.setAudioTrack(controlData);
			hasData = hasData || controlData != null;
		}
		{
			java.io.File controlData = movieFileControl.getData();
			userData.setMovieFile(controlData);
			hasData = hasData || controlData != null;
		}
		{
			userData.setImageMode(imageModeCheckBox.isSelected());
			hasData = true;
		}
		return hasData;
	}

	protected boolean readDataFromIntermediateFilesPanel(LDRAMParameters userData) {
		boolean hasData = false;
		{
			java.io.File controlData = ldramFrameDirectoryControl.getData();
			userData.setLDRAMFrameDirectory(controlData);
			hasData = hasData || controlData != null;
		}
		{
			java.io.File controlData = renderedFrameDirectoryControl.getData();
			userData.setRenderedFrameDirectory(controlData);
			hasData = hasData || controlData != null;
		}
		{
			userData.setKeepIntermediate(keepIntermediateCheckBox.isSelected());
			hasData = true;
		}
		{
			java.io.File controlData = remoteRendererMonitorLocationControl.getData();
			userData.setRemoteRendererMonitorLocation(controlData);
			hasData = hasData || controlData != null;
		}
		{
			userData.setRemoteRender(remoteRenderCheckBox.isSelected());
			hasData = true;
		}
		return hasData;
	}

	protected boolean readDataFromMovieControlPanel(LDRAMParameters userData) {
		boolean hasData = false;
		{
			String userInput = startRenderFrameTextField.getText();
			Long translatedData = null;
			if (userInput != null && !"".equals(userInput.trim())) {
				translatedData = Long.valueOf(userInput);
				hasData = true;
			}
			userData.setStartRenderFrame(translatedData);
		}
		{
			String userInput = endRenderFrameTextField.getText();
			Long translatedData = null;
			if (userInput != null && !"".equals(userInput.trim())) {
				translatedData = Long.valueOf(userInput);
				hasData = true;
			}
			userData.setEndRenderFrame(translatedData);
		}
		{
			String userInput = skipFramesTextField.getText();
			Long translatedData = null;
			if (userInput != null && !"".equals(userInput.trim())) {
				translatedData = Long.valueOf(userInput);
				hasData = true;
			}
			userData.setSkipFrames(translatedData);
		}
		{
			String userInput = framesPerSecondTextField.getText();
			double translatedData = 0.0;
			if (userInput != null && !"".equals(userInput.trim())) {
				translatedData = Double.parseDouble(userInput);
				hasData = true;
			}
			userData.setFramesPerSecond(translatedData);
		}
		{
			String userInput = imageWidthTextField.getText();
			int translatedData = 0;
			if (userInput != null && !"".equals(userInput.trim())) {
				translatedData = Integer.parseInt(userInput);
				hasData = true;
			}
			userData.setImageWidth(translatedData);
		}
		{
			String userInput = imageHeightTextField.getText();
			int translatedData = 0;
			if (userInput != null && !"".equals(userInput.trim())) {
				translatedData = Integer.parseInt(userInput);
				hasData = true;
			}
			userData.setImageHeight(translatedData);
		}
		{
			String userInput = floorTypeTextField.getText();
			String translatedData = userInput;
			hasData = hasData || translatedData != null;
			userData.setFloorType(translatedData);
		}
		{
			String userInput = seamWidthTextField.getText();
			String translatedData = userInput;
			hasData = hasData || translatedData != null;
			userData.setSeamWidth(translatedData);
		}
		{
			String userInput = qualityTextField.getText();
			String translatedData = userInput;
			hasData = hasData || translatedData != null;
			userData.setQuality(translatedData);
		}
		return hasData;
	}

	protected boolean readDataFromProcessLogPanel(LDRAMParameters userData) {
		boolean hasData = false;
		return hasData;
	}

	public void setData(LDRAMParameters panelData) {
		boolean oldSystemSet = this.systemSet;
		this.systemSet = true;
		this.panelData = panelData;
		if (this.panelData != null) {
			this.writeDataToWidgets(panelData);
		} else {
			this.writeDataToWidgets(new LDRAMParameters());
		}
		this.systemSet = oldSystemSet;
	}

	public LDRAMParameters getData() {
		if (this.panelData == null) {
			this.panelData = new LDRAMParameters();
		}
		if (!this.readDataFromWidgets(this.panelData)) {
			this.panelData = null;
		}
		return this.panelData;
	}

	@Override
	public void setEnabled(boolean enabled) {
		super.setEnabled(enabled);
		this.checkEnabled(enabled);
	}

	protected void checkEnabled(boolean enabled) {
		scriptControl.setEnabled(enabled);
		audioTrackControl.setEnabled(enabled);
		movieFileControl.setEnabled(enabled);
		imageModeCheckBox.setEnabled(enabled);
		ldramFrameDirectoryControl.setEnabled(enabled);
		renderedFrameDirectoryControl.setEnabled(enabled);
		keepIntermediateCheckBox.setEnabled(enabled);
		remoteRendererMonitorLocationControl.setEnabled(enabled);
		remoteRenderCheckBox.setEnabled(enabled);
		startRenderFrameTextField.setEnabled(enabled);
		startRenderFrameLabel.setEnabled(enabled);
		endRenderFrameTextField.setEnabled(enabled);
		endRenderFrameLabel.setEnabled(enabled);
		skipFramesTextField.setEnabled(enabled);
		skipFramesLabel.setEnabled(enabled);
		framesPerSecondTextField.setEnabled(enabled);
		framesPerSecondLabel.setEnabled(enabled);
		imageWidthTextField.setEnabled(enabled);
		imageWidthLabel.setEnabled(enabled);
		imageHeightTextField.setEnabled(enabled);
		imageHeightLabel.setEnabled(enabled);
		floorTypeTextField.setEnabled(enabled);
		floorTypeLabel.setEnabled(enabled);
		seamWidthTextField.setEnabled(enabled);
		seamWidthLabel.setEnabled(enabled);
		qualityTextField.setEnabled(enabled);
		qualityLabel.setEnabled(enabled);
		outputTextArea.setEnabled(enabled);
	}
} // End class
