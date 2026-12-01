/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMAssignmentWithoutType extends SimpleNode {
	public LDRAMAssignmentWithoutType(int id) {
		super(id);
	}

	public LDRAMAssignmentWithoutType(LDRAMParser p, int id) {
		super(p, id);
	}

}
