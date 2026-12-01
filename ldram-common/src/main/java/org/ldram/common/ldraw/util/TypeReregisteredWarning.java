/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.util;

public class TypeReregisteredWarning extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public TypeReregisteredWarning() {
		super();
	}

	public TypeReregisteredWarning(String message) {
		super(message);
	}

	public TypeReregisteredWarning(String message, Throwable cause) {
		super(message, cause);
	}

	public TypeReregisteredWarning(Throwable cause) {
		super(cause);
	}

}
