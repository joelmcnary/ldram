/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMHeader extends SimpleNode {
	public LDRAMHeader(int id) {
		super(id);
	}

	public LDRAMHeader(LDRAMParser p, int id) {
		super(p, id);
	}

}
