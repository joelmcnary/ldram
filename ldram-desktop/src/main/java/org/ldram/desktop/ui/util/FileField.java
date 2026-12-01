/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2003-2005 Joel McNary
 */
package org.ldram.desktop.ui.util;

import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.filechooser.FileFilter;

/**
 * DOCUMENT ME!
 *
 * @author mcortez
 *
 * @since 3.4
 */
public class FileField extends JPanel {
	/**
	 * 
	 */
	private static final long serialVersionUID = 3787579752126737203L;

	protected JTextField filePathTextField = null;
	protected JButton promptButton = null;
	protected JLabel fieldPathTextFieldLabel = null;

	protected String fileTypes = null;
	protected boolean settingData = false;
	protected java.io.File selectedFile;
	protected java.io.File currentDirectory;
	protected boolean promptForDirectory;
	protected boolean isSave;
	protected Component rootComponent;
	protected String title;

	private boolean allowsFreeEntry = true;
	private List<FileFieldListener> listenerList = new java.util.ArrayList<FileFieldListener>();

	/**
	 * Creates a new FileField object.
	 */
	public FileField() {
		this.initGUI();
	}

	public FileField(ApplicationData applicationData) {
		this.initGUI();
	}

	/**
	 * DOCUMENT ME!
	 *
	 * @return DOCUMENT ME!
	 */
	public String getLabel() {
		return fieldPathTextFieldLabel.getText();
	}

	/**
	 * DOCUMENT ME!
	 *
	 * @param label DOCUMENT ME!
	 */
	public void setLabel(String label) {
		fieldPathTextFieldLabel.setText(label);
	}

	/**
	 * DOCUMENT ME!
	 *
	 * @return DOCUMENT ME!
	 */
	public String getFileTypes() {
		return this.fileTypes;
	}

	/**
	 * DOCUMENT ME!
	 *
	 * @param aFileTypes DOCUMENT ME!
	 */
	public void setFileTypes(String aFileTypes) {
		this.fileTypes = aFileTypes;

		return;
	}

	/**
	 * DOCUMENT ME!
	 */
	protected void initGUI() {
		GridBagLayout layout = new GridBagLayout();
		this.setLayout(layout);
		{
			filePathTextField = new JTextField();
			filePathTextField.setEditable(this.allowsFreeEntry);
			this.add(filePathTextField, new GridBagConstraints(
					1,
					1,
					1,
					1,
					1.0,
					0.0,
					GridBagConstraints.LINE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 0, 0, 0),
					0,
					0));
		}
		{
			fieldPathTextFieldLabel = new JLabel();
			fieldPathTextFieldLabel.setFont(new Font("Dialog", 0, 10));
			this.add(fieldPathTextFieldLabel, new GridBagConstraints(
					1,
					2,
					1,
					1,
					0.0,
					0.0,
					GridBagConstraints.LINE_START,
					GridBagConstraints.HORIZONTAL,
					new Insets(0, 0, 0, 0),
					0,
					0));
		}
		{
			promptButton = new JButton();
			promptButton.setAction(this.getPromptAction());
			this.add(promptButton, new GridBagConstraints(
					2,
					1,
					1,
					2,
					0.0,
					0.0,
					GridBagConstraints.CENTER,
					GridBagConstraints.NONE,
					new Insets(0, 5, 0, 0),
					0,
					0));
		}
	}

	private Action getPromptAction() {
		Action promptAction = new AbstractAction() {

			private static final long serialVersionUID = -1798837085135977308L;

			@Override
			public void actionPerformed(ActionEvent arg0) {
				FileField.this.promptFor();
			}

		};
		promptAction.putValue(Action.LARGE_ICON_KEY, IconFactory.getIcon("/toolbarButtonGraphics/general/Open24.gif"));
		promptAction.putValue(Action.SHORT_DESCRIPTION, "Select a file");

		return promptAction;
	}

	/**
	 * DOCUMENT ME!
	 */
	public void promptFor() {
		if (this.promptForDirectory) {
			File newFile = DirectoryChooser.getDirectory(currentDirectory, title);
			if (newFile != null) {
				selectedFile = newFile;
				currentDirectory = newFile;
			}
		} else {
			JFileChooser fileChooser = new JFileChooser();
			if (title != null && !"".equals(title.trim())) {
				fileChooser.setDialogTitle(title);
			}
			fileChooser.setCurrentDirectory(this.currentDirectory);
			if (selectedFile != null) {
				fileChooser.setSelectedFile(selectedFile);
			}
			if ((this.getFileTypes() != null) && !"".equals(this.getFileTypes())) {
				FileFilter filter = new ExtensionFilter(this.getFileTypes());
				fileChooser.setFileFilter(filter);
			}
			int result;
			if (isSave) {
				result = fileChooser.showSaveDialog(rootComponent);
			} else {
				result = fileChooser.showOpenDialog(rootComponent);
			}
			if (result == JFileChooser.APPROVE_OPTION) {
				selectedFile = fileChooser.getSelectedFile();
				currentDirectory = fileChooser.getCurrentDirectory();
			}
		}
		this.setSelectedFile(selectedFile);

		if (selectedFile != null) {
			this.filePathTextField.setText(selectedFile.getAbsolutePath());
		}

		return;
	}

	public void setSelectedFile(File selectedFile) {
		this.selectedFile = selectedFile;
		if (this.selectedFile != null) {
			this.filePathTextField.setText(this.selectedFile.getAbsolutePath());
			this.fileSet(this.selectedFile);
		} else {
			this.filePathTextField.setText(null);
			this.fileCleared();
		}
	}

	public java.io.File getCurrentDirectory() {
		return this.currentDirectory;
	}

	public void setCurrentDirectory(java.io.File currentDirectory) {
		this.currentDirectory = currentDirectory;
	}

	public boolean getPromptForDirectory() {
		return this.promptForDirectory;
	}

	public void setPromptForDirectory(boolean promptForDirectory) {
		this.promptForDirectory = promptForDirectory;
	}

	public boolean getIsSave() {
		return this.isSave;
	}

	public void setIsSave(boolean isSave) {
		this.isSave = isSave;
	}

	public Component getRootComponent() {
		return this.rootComponent;
	}

	public void setRootComponent(Component rootComponent) {
		this.rootComponent = rootComponent;
	}

	public String getTitle() {
		return this.title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public java.io.File getSelectedFile() {
		return this.selectedFile;
	}

	public void setAllowsFreeEntry(boolean allowsFreeEntry) {
		if (this.filePathTextField != null) {
			this.filePathTextField.setEditable(allowsFreeEntry);
		}
		this.allowsFreeEntry = allowsFreeEntry;
	}

	public void addListener(FileFieldListener l) {
		this.listenerList.add(l);
	}

	public void removeListener(FileFieldListener l) {
		this.listenerList.remove(l);
	}

	protected void fileSet(File aFile) {
		for (FileFieldListener l : listenerList) {
			l.fileSet(aFile);
		}
	}

	protected void fileCleared() {
		for (FileFieldListener l : listenerList) {
			l.fileCleared();
		}
	}

	public void setData(File file) {
		this.setSelectedFile(file);
	}

	public File getData() {
		return this.getSelectedFile();
	}
}
