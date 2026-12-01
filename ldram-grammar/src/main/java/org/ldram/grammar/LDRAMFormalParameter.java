/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMFormalParameter extends SimpleNode {
	public LDRAMFormalParameter(int id) {
		super(id);
	}

	public LDRAMFormalParameter(LDRAMParser p, int id) {
		super(p, id);
	}

}
