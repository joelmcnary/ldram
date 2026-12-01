/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2006 Joel McNary
 */
package org.ldram.common.util;

public interface NativeCommandProcessListener {
	public void lineRead(String aLine);

	public void exceptionThrown(Throwable t);

}
