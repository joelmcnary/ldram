/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMFunctionStatement extends SimpleNode {
	public LDRAMFunctionStatement(int id) {
		super(id);
	}

	public LDRAMFunctionStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
