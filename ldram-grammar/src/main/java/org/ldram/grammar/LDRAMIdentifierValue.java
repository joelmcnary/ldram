/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMIdentifierValue extends SimpleNode {
	public LDRAMIdentifierValue(int id) {
		super(id);
	}

	public LDRAMIdentifierValue(LDRAMParser p, int id) {
		super(p, id);
	}

}
