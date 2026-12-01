/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.exception;

public class InterpreterRuntimeException extends Exception {

	public InterpreterRuntimeException() {
		super();
	}

	public InterpreterRuntimeException(String arg0, Throwable arg1) {
		super(arg0, arg1);
	}

	public InterpreterRuntimeException(String arg0) {
		super(arg0);
	}

	public InterpreterRuntimeException(Throwable arg0) {
		super(arg0);
	}

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

}
