/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public interface LDRAMParserTreeConstants {
	public int JJTSYNTAX = 0;
	public int JJTHEADER = 1;
	public int JJTHEADERSTATEMENT = 2;
	public int JJTUSESTATEMENT = 3;
	public int JJTSCENESTATEMENT = 4;
	public int JJTTOPLEVELSTATEMENTLISTPRIME = 5;
	public int JJTTOPLEVELSTATEMENT = 6;
	public int JJTTOPLEVELSTATEMENTLIST = 7;
	public int JJTMODULEDEF = 8;
	public int JJTIDENTIFIER = 9;
	public int JJTMODULESTATEMENTLIST = 10;
	public int JJTMODULESTATEMENTLISTPRIME = 11;
	public int JJTMODULESTATEMENT = 12;
	public int JJTFUNCTIONDEF = 13;
	public int JJTTYPE = 14;
	public int JJTFORMALPARAMETERS = 15;
	public int JJTFORMALPARAMETERSPRIME = 16;
	public int JJTFORMALPARAMETER = 17;
	public int JJTFORMALPARAMETERSDOUBLEPRIME = 18;
	public int JJTFUNCTIONSTATEMENTLIST = 19;
	public int JJTFUNCTIONSTATEMENTLISTPRIME = 20;
	public int JJTFUNCTIONSTATEMENT = 21;
	public int JJTIFSTATEMENT = 22;
	public int JJTLOGICALORSTATEMENT = 23;
	public int JJTLOGICALANDSTATEMENT = 24;
	public int JJTEQUALITYSTATEMENT = 25;
	public int JJTARGUMENT = 26;
	public int JJTNONNUMBERCONSTANT = 27;
	public int JJTPOINTCONST = 28;
	public int JJTADDEXPR = 29;
	public int JJTMULTEXPR = 30;
	public int JJTEXPONENTEXPR = 31;
	public int JJTGROUPING = 32;
	public int JJTATOMIC = 33;
	public int JJTNUMCONST = 34;
	public int JJTNEGATIVENUMERIC = 35;
	public int JJTNUMERIC = 36;
	public int JJTIDENTIFIERVALUE = 37;
	public int JJTIDENTIFIERPATH = 38;
	public int JJTIDENTIFIERPATHPRIME = 39;
	public int JJTIDENTIFIERVALUEPRIME = 40;
	public int JJTMETHODIDENTIFIER = 41;
	public int JJTMETHODIDENTIFIERPRIME = 42;
	public int JJTARGUMENTLIST = 43;
	public int JJTARGUMENTLISTPRIME = 44;
	public int JJTARGUMENTLISTDOUBLEPRIME = 45;
	public int JJTFUNCTIONCALL = 46;
	public int JJTEXPONENTEXPRPRIME = 47;
	public int JJTPOWEROP = 48;
	public int JJTMULTEXPRPRIME = 49;
	public int JJTMULTIPLIER = 50;
	public int JJTMULTIPLYOP = 51;
	public int JJTDIVIDEOP = 52;
	public int JJTMODULUSOP = 53;
	public int JJTADDEXPRPRIME = 54;
	public int JJTADDER = 55;
	public int JJTADDOP = 56;
	public int JJTSUBTRACTOP = 57;
	public int JJTTRANSFORMCONST = 58;
	public int JJTMATRIXCONST = 59;
	public int JJTTRANSFORMDATACONST = 60;
	public int JJTPOINT = 61;
	public int JJTROTATION = 62;
	public int JJTROTATIONCONST = 63;
	public int JJTSCALE = 64;
	public int JJTSCALECONST = 65;
	public int JJTNULLCONST = 66;
	public int JJTSTRINGCONST = 67;
	public int JJTARGUMENTTIMEEXPR = 68;
	public int JJTTIMEEXPRPRIME = 69;
	public int JJTTIMEEXPRDOUBLEPRIME = 70;
	public int JJTFRAMEEXPR = 71;
	public int JJTEQUALITYPRIME = 72;
	public int JJTCONDITIONAL = 73;
	public int JJTLESSTHANOP = 74;
	public int JJTGREATERTHANOP = 75;
	public int JJTLESSTHANEQUALSOP = 76;
	public int JJTGREATERTHANEQUALSOP = 77;
	public int JJTEQUALSOP = 78;
	public int JJTNOTEQUALSOP = 79;
	public int JJTLOGICALANDPRIME = 80;
	public int JJTLOGICALANDOP = 81;
	public int JJTLOGICALORPRIME = 82;
	public int JJTLOGICALOR = 83;
	public int JJTLOGICALOROP = 84;
	public int JJTLOGICALXOROP = 85;
	public int JJTELSESTATEMENT = 86;
	public int JJTELSESTATEMENTPRIME = 87;
	public int JJTWHILESTATEMENT = 88;
	public int JJTDOSTATEMENT = 89;
	public int JJTFUNCTIONSTATEMENTPRIME = 90;
	public int JJTASSIGNMENTSTATEMENT = 91;
	public int JJTASSIGNMENTWITHTYPE = 92;
	public int JJTASSIGNMENTWITHOUTTYPE = 93;
	public int JJTRETURNSTATEMENT = 94;
	public int JJTCLASSDEF = 95;
	public int JJTCLASSSTATEMENTLIST = 96;
	public int JJTCLASSSTATEMENTLISTPRIME = 97;
	public int JJTCLASSSTATEMENT = 98;
	public int JJTMEMBERDEF = 99;
	public int JJTMETHODDEF = 100;
	public int JJTMETHODSTATEMENTLIST = 101;
	public int JJTMETHODSTATEMENTLISTPRIME = 102;
	public int JJTMETHODSTATEMENT = 103;
	public int JJTANIMATIONSTATEMENT = 104;
	public int JJTTIMEEXPR = 105;
	public int JJTANIMATIONSTATEMENTPRIME = 106;
	public int JJTSHIFTSTATEMENT = 107;
	public int JJTABSOLUTE = 108;
	public int JJTABSOLUTEPRIME = 109;
	public int JJTROTATESTATEMENT = 110;
	public int JJTSCALESTATEMENT = 111;
	public int JJTTRANSFORMSTATEMENT = 112;
	public int JJTTRANSLATESTATEMENT = 113;
	public int JJTTRANSFORMDATA = 114;
	public int JJTSHOWSTATEMENT = 115;
	public int JJTHIDESTATEMENT = 116;
	public int JJTCOLORSTATEMENT = 117;
	public int JJTADDSTATEMENT = 118;
	public int JJTREMOVESTATEMENT = 119;
	public int JJTOBJECTCALLSTATEMENT = 120;
	public int JJTTOPLEVELANIMATIONSTATEMENT = 121;
	public int JJTTOPLEVELANIMATIONSTATEMENTPRIME = 122;
	public int JJTENDSTATEMENT = 123;

	public String[] jjtNodeName = {
				"Syntax",
				"Header",
				"HeaderStatement",
				"UseStatement",
				"SceneStatement",
				"TopLevelStatementListPrime",
				"TopLevelStatement",
				"TopLevelStatementList",
				"ModuleDef",
				"Identifier",
				"ModuleStatementList",
				"ModuleStatementListPrime",
				"ModuleStatement",
				"FunctionDef",
				"Type",
				"FormalParameters",
				"FormalParametersPrime",
				"FormalParameter",
				"FormalParametersDoublePrime",
				"FunctionStatementList",
				"FunctionStatementListPrime",
				"FunctionStatement",
				"IfStatement",
				"LogicalOrStatement",
				"LogicalAndStatement",
				"EqualityStatement",
				"Argument",
				"NonNumberConstant",
				"PointConst",
				"AddExpr",
				"MultExpr",
				"ExponentExpr",
				"Grouping",
				"Atomic",
				"NumConst",
				"NegativeNumeric",
				"Numeric",
				"IdentifierValue",
				"IdentifierPath",
				"IdentifierPathPrime",
				"IdentifierValuePrime",
				"MethodIdentifier",
				"MethodIdentifierPrime",
				"ArgumentList",
				"ArgumentListPrime",
				"ArgumentListDoublePrime",
				"FunctionCall",
				"ExponentExprPrime",
				"PowerOp",
				"MultExprPrime",
				"Multiplier",
				"MultiplyOp",
				"DivideOp",
				"ModulusOp",
				"AddExprPrime",
				"Adder",
				"AddOp",
				"SubtractOp",
				"TransformConst",
				"MatrixConst",
				"TransformDataConst",
				"Point",
				"Rotation",
				"RotationConst",
				"Scale",
				"ScaleConst",
				"NullConst",
				"StringConst",
				"ArgumentTimeExpr",
				"TimeExprPrime",
				"TimeExprDoublePrime",
				"FrameExpr",
				"EqualityPrime",
				"Conditional",
				"LessThanOp",
				"GreaterThanOp",
				"LessThanEqualsOp",
				"GreaterThanEqualsOp",
				"EqualsOp",
				"NotEqualsOp",
				"LogicalAndPrime",
				"LogicalAndOp",
				"LogicalOrPrime",
				"LogicalOr",
				"LogicalOrOp",
				"LogicalXorOp",
				"ElseStatement",
				"ElseStatementPrime",
				"WhileStatement",
				"DoStatement",
				"FunctionStatementPrime",
				"AssignmentStatement",
				"AssignmentWithType",
				"AssignmentWithoutType",
				"ReturnStatement",
				"ClassDef",
				"ClassStatementList",
				"ClassStatementListPrime",
				"ClassStatement",
				"MemberDef",
				"MethodDef",
				"MethodStatementList",
				"MethodStatementListPrime",
				"MethodStatement",
				"AnimationStatement",
				"TimeExpr",
				"AnimationStatementPrime",
				"ShiftStatement",
				"Absolute",
				"AbsolutePrime",
				"RotateStatement",
				"ScaleStatement",
				"TransformStatement",
				"TranslateStatement",
				"TransformData",
				"ShowStatement",
				"HideStatement",
				"ColorStatement",
				"AddStatement",
				"RemoveStatement",
				"ObjectCallStatement",
				"TopLevelAnimationStatement",
				"TopLevelAnimationStatementPrime",
				"EndStatement",
	};
}
