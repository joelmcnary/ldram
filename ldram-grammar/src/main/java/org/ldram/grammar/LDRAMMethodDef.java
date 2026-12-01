/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMMethodDef extends SimpleNode {
	public LDRAMMethodDef(int id) {
		super(id);
	}

	public LDRAMMethodDef(LDRAMParser p, int id) {
		super(p, id);
	}

}
