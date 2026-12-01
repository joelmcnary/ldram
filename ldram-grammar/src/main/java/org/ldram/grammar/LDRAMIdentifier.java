/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMIdentifier extends SimpleNode {
	public LDRAMIdentifier(int id) {
		super(id);
	}

	public LDRAMIdentifier(LDRAMParser p, int id) {
		super(p, id);
	}

}
