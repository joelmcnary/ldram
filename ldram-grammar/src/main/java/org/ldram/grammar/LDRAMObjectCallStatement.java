/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMObjectCallStatement extends SimpleNode {
	public LDRAMObjectCallStatement(int id) {
		super(id);
	}

	public LDRAMObjectCallStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
