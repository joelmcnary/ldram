/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2006 Joel McNary
 */
package org.ldram.common.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class NativeCommandResults {
	private int exitValue;
	private String outputString;
	private Throwable outputError;

	private String errorString;
	private Throwable errorError;
}
