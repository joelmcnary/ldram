/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMIdentifierValuePrime extends SimpleNode {
	public LDRAMIdentifierValuePrime(int id) {
		super(id);
	}

	public LDRAMIdentifierValuePrime(LDRAMParser p, int id) {
		super(p, id);
	}

}
