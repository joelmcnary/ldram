/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMArgumentList extends SimpleNode {
	public LDRAMArgumentList(int id) {
		super(id);
	}

	public LDRAMArgumentList(LDRAMParser p, int id) {
		super(p, id);
	}

}
