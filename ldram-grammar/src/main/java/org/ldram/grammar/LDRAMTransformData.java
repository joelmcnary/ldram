/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMTransformData extends SimpleNode {
	public LDRAMTransformData(int id) {
		super(id);
	}

	public LDRAMTransformData(LDRAMParser p, int id) {
		super(p, id);
	}

}
