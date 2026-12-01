/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMMethodStatement extends SimpleNode {
	public LDRAMMethodStatement(int id) {
		super(id);
	}

	public LDRAMMethodStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
