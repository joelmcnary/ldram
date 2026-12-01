/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMTopLevelAnimationStatement extends SimpleNode {
	public LDRAMTopLevelAnimationStatement(int id) {
		super(id);
	}

	public LDRAMTopLevelAnimationStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
