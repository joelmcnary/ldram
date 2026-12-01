/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.util;

import org.ldram.common.ldraw.file.Comment;

public interface ExtensionHandler {

	public Comment parseComment(String comment, String[] parsedComment);

}
