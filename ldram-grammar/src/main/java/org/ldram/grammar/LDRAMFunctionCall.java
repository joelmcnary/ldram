/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMFunctionCall extends SimpleNode {
	public LDRAMFunctionCall(int id) {
		super(id);
	}

	public LDRAMFunctionCall(LDRAMParser p, int id) {
		super(p, id);
	}

}
