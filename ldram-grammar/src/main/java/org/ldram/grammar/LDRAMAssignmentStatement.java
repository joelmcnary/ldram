/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMAssignmentStatement extends SimpleNode {
	public LDRAMAssignmentStatement(int id) {
		super(id);
	}

	public LDRAMAssignmentStatement(LDRAMParser p, int id) {
		super(p, id);
	}

}
