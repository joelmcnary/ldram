/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMElseStatement extends SimpleNode {
	public LDRAMElseStatement(int id) {
		super(id);
	}

	public LDRAMElseStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
