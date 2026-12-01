/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2015 Joel McNary
 */
package org.ldram.desktop.ui.util;

import javax.swing.ImageIcon;

public class IconFactory {

	public static javax.swing.Icon getIcon(String pathIncludingLeadingSlash) {
		String path = pathIncludingLeadingSlash;
		java.net.URL imgURL = IconFactory.class.getResource(path);
		if (imgURL != null) {
			return new ImageIcon(imgURL);
		} else {
			System.err.println("Couldn't find file: " + path);
			return null;
		}
	}

}
