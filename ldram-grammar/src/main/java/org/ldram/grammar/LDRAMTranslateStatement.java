/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMTranslateStatement extends SimpleNode {
	public LDRAMTranslateStatement(int id) {
		super(id);
	}

	public LDRAMTranslateStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
