/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public interface LDRAMParserConstants {

	int EOF = 0;
	int SINGLE_LINE_COMMENT = 8;
	int MULTI_LINE_COMMENT = 9;
	int IF = 11;
	int WHILE = 12;
	int DO = 13;
	int RETURN = 14;
	int ELSE = 15;
	int FOR = 16;
	int IN = 17;
	int NULL = 18;
	int XOR = 19;
	int AND = 20;
	int OR = 21;
	int END = 22;
	int HIDE = 23;
	int SHOW = 24;
	int SCALE = 25;
	int COLOR = 26;
	int ROTATE = 27;
	int REMOVE = 28;
	int ABSOLUTE = 29;
	int TRANSLATE = 30;
	int SHIFT = 31;
	int TRANSFORM = 32;
	int ADD = 33;
	int STRING_LITERAL = 34;
	int INTEGER_LITERAL = 35;
	int DECIMAL_LITERAL = 36;
	int HEX_LITERAL = 37;
	int OCTAL_LITERAL = 38;
	int FLOATING_POINT_LITERAL = 39;
	int EXPONENT = 40;
	int LANGUAGE_TYPES = 41;
	int POINT = 42;
	int MATRIX = 43;
	int TRANSFORM_DATA = 44;
	int NUMBER = 45;
	int BOOLEAN = 46;
	int OBJECT = 47;
	int ROTATION = 48;
	int SCALE_TYPE = 49;
	int IDENTIFIER = 50;

	int DEFAULT = 0;
	int IN_SINGLE_LINE_COMMENT = 1;
	int IN_MULTI_LINE_COMMENT = 2;

	String[] tokenImage = {
				"<EOF>",
				"\" \"",
				"\"\\t\"",
				"\"\\n\"",
				"\"\\r\"",
				"\"\\f\"",
				"\"//\"",
				"\"/*\"",
				"<SINGLE_LINE_COMMENT>",
				"\"*/\"",
				"<token of kind 10>",
				"\"if\"",
				"\"while\"",
				"\"do\"",
				"\"return\"",
				"\"else\"",
				"\"for\"",
				"\"in\"",
				"\"null\"",
				"\"XOR\"",
				"\"AND\"",
				"\"OR\"",
				"\"END\"",
				"\"HIDE\"",
				"\"SHOW\"",
				"\"SCALE\"",
				"\"COLOR\"",
				"\"ROTATE\"",
				"\"REMOVE\"",
				"\"ABSOLUTE\"",
				"\"TRANSLATE\"",
				"\"SHIFT\"",
				"\"TRANSFORM\"",
				"\"ADD\"",
				"<STRING_LITERAL>",
				"<INTEGER_LITERAL>",
				"<DECIMAL_LITERAL>",
				"<HEX_LITERAL>",
				"<OCTAL_LITERAL>",
				"<FLOATING_POINT_LITERAL>",
				"<EXPONENT>",
				"<LANGUAGE_TYPES>",
				"\"point\"",
				"\"matrix\"",
				"\"t_data\"",
				"\"number\"",
				"\"boolean\"",
				"\"object\"",
				"\"rotation\"",
				"\"scale\"",
				"<IDENTIFIER>",
				"\";\"",
				"\"#USE\"",
				"\"#SCENE\"",
				"\"{\"",
				"\"}\"",
				"\"@module\"",
				"\"@function\"",
				"\"(\"",
				"\")\"",
				"\",\"",
				"\"!{\"",
				"\"-\"",
				"\"::\"",
				"\".\"",
				"\"@\"",
				"\"^\"",
				"\"*\"",
				"\"/\"",
				"\"%\"",
				"\"+\"",
				"\"#{\"",
				"\"<\"",
				"\">\"",
				"\"@{\"",
				"\"${\"",
				"\"&{\"",
				"\":\"",
				"\"&\"",
				"\"<=\"",
				"\">=\"",
				"\"==\"",
				"\"=\"",
				"\"!=\"",
				"\"<>\"",
				"\"&&\"",
				"\"||\"",
				"\"@class\"",
				"\"@method\"",
	};

}
