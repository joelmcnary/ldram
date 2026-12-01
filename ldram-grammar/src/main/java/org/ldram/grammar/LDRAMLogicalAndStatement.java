/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMLogicalAndStatement extends SimpleNode {
	public LDRAMLogicalAndStatement(int id) {
		super(id);
	}

	public LDRAMLogicalAndStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
