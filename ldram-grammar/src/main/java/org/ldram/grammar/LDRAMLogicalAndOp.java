/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMLogicalAndOp extends SimpleNode {
	public LDRAMLogicalAndOp(int id) {
		super(id);
	}

	public LDRAMLogicalAndOp(LDRAMParser p, int id) {
		super(p, id);
	}

}
