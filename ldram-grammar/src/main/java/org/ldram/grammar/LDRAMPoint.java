/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMPoint extends SimpleNode {
	public LDRAMPoint(int id) {
		super(id);
	}

	public LDRAMPoint(LDRAMParser p, int id) {
		super(p, id);
	}

}
