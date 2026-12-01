/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMEqualityStatement extends SimpleNode {
	public LDRAMEqualityStatement(int id) {
		super(id);
	}

	public LDRAMEqualityStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
