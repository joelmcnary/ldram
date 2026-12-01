/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMDoStatement extends SimpleNode {
	public LDRAMDoStatement(int id) {
		super(id);
	}

	public LDRAMDoStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
