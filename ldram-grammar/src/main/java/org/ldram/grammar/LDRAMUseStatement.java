/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMUseStatement extends SimpleNode {
	public LDRAMUseStatement(int id) {
		super(id);
	}

	public LDRAMUseStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
