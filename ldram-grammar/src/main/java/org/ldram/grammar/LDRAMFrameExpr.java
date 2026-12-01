/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMFrameExpr extends SimpleNode {
	public LDRAMFrameExpr(int id) {
		super(id);
	}

	public LDRAMFrameExpr(LDRAMParser p, int id) {
		super(p, id);
	}

}
