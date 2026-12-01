/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMSyntax extends SimpleNode {
	public LDRAMSyntax(int id) {
		super(id);
	}

	public LDRAMSyntax(LDRAMParser p, int id) {
		super(p, id);
	}

}
