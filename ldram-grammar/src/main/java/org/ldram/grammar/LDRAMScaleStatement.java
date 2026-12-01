/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMScaleStatement extends SimpleNode {
	public LDRAMScaleStatement(int id) {
		super(id);
	}

	public LDRAMScaleStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
