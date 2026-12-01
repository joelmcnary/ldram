/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMIfStatement extends SimpleNode {
	public LDRAMIfStatement(int id) {
		super(id);
	}

	public LDRAMIfStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
