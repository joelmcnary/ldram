/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop.ui.control;

import org.ldram.desktop.ui.util.ApplicationData;
import org.ldram.desktop.ui.util.FileField;

public class DirectoryBrowser extends FileField {

	public DirectoryBrowser(ApplicationData applicationData) {
		super(applicationData);
		this.setPromptForDirectory(true);
	}

	private static final long serialVersionUID = 1L;

}
