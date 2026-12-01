/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMAtomic extends SimpleNode {
	public LDRAMAtomic(int id) {
		super(id);
	}

	public LDRAMAtomic(LDRAMParser p, int id) {
		super(p, id);
	}

}
