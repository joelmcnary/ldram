/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2014 Joel McNary
 */
package org.ldram.desktop.ui.util;

import java.io.File;

public interface FileFieldListener {

	public void fileSet(File setFile);

	public void fileCleared();
}
