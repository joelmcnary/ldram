/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.common.util;

public class DefaultProcessListener implements NativeCommandProcessListener {

	boolean isErrorListener;

	public DefaultProcessListener(boolean isError) {
		isErrorListener = isError;
	}

	@Override
	public void lineRead(String aLine) {
		if (isErrorListener) {
			System.err.println(aLine);
		} else {
			System.out.println(aLine);
		}

	}

	@Override
	public void exceptionThrown(Throwable t) {
		System.err.println("Error Thrown from listening to process: ");
		t.printStackTrace(System.err);
	}

}
