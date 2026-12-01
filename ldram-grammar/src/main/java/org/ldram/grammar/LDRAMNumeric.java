/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMNumeric extends SimpleNode {
	public LDRAMNumeric(int id) {
		super(id);
	}

	public LDRAMNumeric(LDRAMParser p, int id) {
		super(p, id);
	}

}
