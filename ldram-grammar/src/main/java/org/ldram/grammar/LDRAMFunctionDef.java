/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMFunctionDef extends SimpleNode {
	public LDRAMFunctionDef(int id) {
		super(id);
	}

	public LDRAMFunctionDef(LDRAMParser p, int id) {
		super(p, id);
	}

}
