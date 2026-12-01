/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMAddStatement extends SimpleNode {
	public LDRAMAddStatement(int id) {
		super(id);
	}

	public LDRAMAddStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
