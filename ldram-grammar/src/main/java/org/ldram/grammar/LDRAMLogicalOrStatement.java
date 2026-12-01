/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMLogicalOrStatement extends SimpleNode {
	public LDRAMLogicalOrStatement(int id) {
		super(id);
	}

	public LDRAMLogicalOrStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
