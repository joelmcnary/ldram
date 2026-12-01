/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop.ui.util;

public class RefreshEvent {

	public static final String ALL = "All";

	private String type;

	public RefreshEvent(String aType) {
		type = aType;
	}

	public String getType() {
		return type;
	}
}
