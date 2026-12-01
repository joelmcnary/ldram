/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMFunctionStatementList extends SimpleNode {
	public LDRAMFunctionStatementList(int id) {
		super(id);
	}

	public LDRAMFunctionStatementList(LDRAMParser p, int id) {
		super(p, id);
	}

}
