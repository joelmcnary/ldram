/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMTopLevelStatementList extends SimpleNode {
	public LDRAMTopLevelStatementList(int id) {
		super(id);
	}

	public LDRAMTopLevelStatementList(LDRAMParser p, int id) {
		super(p, id);
	}

}
