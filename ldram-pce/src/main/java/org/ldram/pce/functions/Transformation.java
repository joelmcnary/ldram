/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.functions;

import org.ldram.pce.exception.InterpreterRuntimeException;

public interface Transformation {

	void runTransformation(long currentFrame) throws InterpreterRuntimeException;

}
