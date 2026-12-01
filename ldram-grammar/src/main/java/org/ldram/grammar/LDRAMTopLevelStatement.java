/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMTopLevelStatement extends SimpleNode {
	public LDRAMTopLevelStatement(int id) {
		super(id);
	}

	public LDRAMTopLevelStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
