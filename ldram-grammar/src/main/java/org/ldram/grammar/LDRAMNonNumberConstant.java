/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMNonNumberConstant extends SimpleNode {
	public LDRAMNonNumberConstant(int id) {
		super(id);
	}

	public LDRAMNonNumberConstant(LDRAMParser p, int id) {
		super(p, id);
	}

}
