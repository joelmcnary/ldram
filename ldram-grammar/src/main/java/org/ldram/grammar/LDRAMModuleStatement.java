/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMModuleStatement extends SimpleNode {
	public LDRAMModuleStatement(int id) {
		super(id);
	}

	public LDRAMModuleStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
