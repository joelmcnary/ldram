/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMType extends SimpleNode {
	public LDRAMType(int id) {
		super(id);
	}

	public LDRAMType(LDRAMParser p, int id) {
		super(p, id);
	}

}
