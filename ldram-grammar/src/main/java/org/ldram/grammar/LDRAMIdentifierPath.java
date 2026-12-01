/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMIdentifierPath extends SimpleNode {
	public LDRAMIdentifierPath(int id) {
		super(id);
	}

	public LDRAMIdentifierPath(LDRAMParser p, int id) {
		super(p, id);
	}

}
