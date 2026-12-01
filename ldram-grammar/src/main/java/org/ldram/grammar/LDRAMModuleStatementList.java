/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMModuleStatementList extends SimpleNode {
	public LDRAMModuleStatementList(int id) {
		super(id);
	}

	public LDRAMModuleStatementList(LDRAMParser p, int id) {
		super(p, id);
	}

}
