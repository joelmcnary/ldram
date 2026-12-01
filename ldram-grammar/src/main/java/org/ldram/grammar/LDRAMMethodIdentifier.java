/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMMethodIdentifier extends SimpleNode {
	public LDRAMMethodIdentifier(int id) {
		super(id);
	}

	public LDRAMMethodIdentifier(LDRAMParser p, int id) {
		super(p, id);
	}

}
