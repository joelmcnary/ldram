/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMAddOp extends SimpleNode {
	public LDRAMAddOp(int id) {
		super(id);
	}

	public LDRAMAddOp(LDRAMParser p, int id) {
		super(p, id);
	}

}
