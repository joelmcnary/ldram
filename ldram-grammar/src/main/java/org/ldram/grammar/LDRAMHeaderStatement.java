/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMHeaderStatement extends SimpleNode {
	public LDRAMHeaderStatement(int id) {
		super(id);
	}

	public LDRAMHeaderStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
