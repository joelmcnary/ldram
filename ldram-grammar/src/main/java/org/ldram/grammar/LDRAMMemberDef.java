/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMMemberDef extends SimpleNode {
	public LDRAMMemberDef(int id) {
		super(id);
	}

	public LDRAMMemberDef(LDRAMParser p, int id) {
		super(p, id);
	}

}
