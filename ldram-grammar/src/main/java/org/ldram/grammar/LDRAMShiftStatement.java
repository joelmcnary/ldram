/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMShiftStatement extends SimpleNode {
	public LDRAMShiftStatement(int id) {
		super(id);
	}

	public LDRAMShiftStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
