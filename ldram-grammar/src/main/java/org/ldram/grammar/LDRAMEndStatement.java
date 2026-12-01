/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMEndStatement extends SimpleNode {
	public LDRAMEndStatement(int id) {
		super(id);
	}

	public LDRAMEndStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
