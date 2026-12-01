/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMPowerOp extends SimpleNode {
	public LDRAMPowerOp(int id) {
		super(id);
	}

	public LDRAMPowerOp(LDRAMParser p, int id) {
		super(p, id);
	}

}
