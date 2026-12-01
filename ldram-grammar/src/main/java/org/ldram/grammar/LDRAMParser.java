/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.grammar;

public class LDRAMParser/* @bgen(jjtree) */ implements LDRAMParserTreeConstants, LDRAMParserConstants {/*
																																			 * @bgen
																																			 * (
																																			 * jjtree)
																																			 */
	protected JJTLDRAMParserState jjtree = new JJTLDRAMParserState();

	public static void main(String[] argv) throws ParseException {
		LDRAMParser parser = new LDRAMParser(System.in);
		parser.Syntax();
	}

	public static SimpleNode parseInput(java.io.InputStream in) throws ParseException {
		LDRAMParser parser = new LDRAMParser(in);
		return parser.Syntax();
	}

	final public SimpleNode Syntax() throws ParseException {
		/* @bgen(jjtree) Syntax */
		LDRAMSyntax jjtn000 = new LDRAMSyntax(JJTSYNTAX);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			Header();
			TopLevelStatementListPrime();
			jj_consume_token(0);
			jjtree.closeNodeScope(jjtn000, true);
			jjtc000 = false;
			{
				if (true)
					return jjtn000;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
		throw new Error("Missing return statement in function");
	}

	final public void Header() throws ParseException {
		/* @bgen(jjtree) Header */
		LDRAMHeader jjtn000 = new LDRAMHeader(JJTHEADER);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 52:
			case 53:
				HeaderStatement();
				jj_consume_token(51);
				Header();
				break;
			default:
				jj_la1[0] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void HeaderStatement() throws ParseException {
		/* @bgen(jjtree) HeaderStatement */
		LDRAMHeaderStatement jjtn000 = new LDRAMHeaderStatement(JJTHEADERSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 52:
				UseStatement();
				break;
			case 53:
				SceneStatement();
				break;
			default:
				jj_la1[1] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void UseStatement() throws ParseException {
		/* @bgen(jjtree) UseStatement */
		LDRAMUseStatement jjtn000 = new LDRAMUseStatement(JJTUSESTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		Token t;
		try {
			jj_consume_token(52);
			t = jj_consume_token(STRING_LITERAL);
			jjtree.closeNodeScope(jjtn000, true);
			jjtc000 = false;
			{
				jjtn000.getNodeValue().setStringValue(t.image);
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void SceneStatement() throws ParseException {
		/* @bgen(jjtree) SceneStatement */
		LDRAMSceneStatement jjtn000 = new LDRAMSceneStatement(JJTSCENESTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		Token t;
		try {
			jj_consume_token(53);
			t = jj_consume_token(STRING_LITERAL);
			jjtree.closeNodeScope(jjtn000, true);
			jjtc000 = false;
			{
				jjtn000.getNodeValue().setStringValue(t.image);
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TopLevelStatementListPrime() throws ParseException {
		/* @bgen(jjtree) TopLevelStatementListPrime */
		LDRAMTopLevelStatementListPrime jjtn000 = new LDRAMTopLevelStatementListPrime(JJTTOPLEVELSTATEMENTLISTPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case INTEGER_LITERAL:
			case FLOATING_POINT_LITERAL:
			case IDENTIFIER:
			case 54:
			case 56:
			case 57:
			case 58:
			case 62:
			case 65:
			case 76:
			case 78:
			case 87:
				TopLevelStatement();
				TopLevelStatementListPrime();
				break;
			default:
				jj_la1[2] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TopLevelStatement() throws ParseException {
		/* @bgen(jjtree) TopLevelStatement */
		LDRAMTopLevelStatement jjtn000 = new LDRAMTopLevelStatement(JJTTOPLEVELSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 54:
				TopLevelStatementList();
				break;
			case 56:
				ModuleDef();
				break;
			case 57:
				FunctionDef();
				break;
			case 87:
				ClassDef();
				break;
			case INTEGER_LITERAL:
			case FLOATING_POINT_LITERAL:
			case IDENTIFIER:
			case 58:
			case 62:
			case 65:
			case 76:
			case 78:
				TopLevelAnimationStatement();
				break;
			default:
				jj_la1[3] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TopLevelStatementList() throws ParseException {
		/* @bgen(jjtree) TopLevelStatementList */
		LDRAMTopLevelStatementList jjtn000 = new LDRAMTopLevelStatementList(JJTTOPLEVELSTATEMENTLIST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(54);
			TopLevelStatementListPrime();
			jj_consume_token(55);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ModuleDef() throws ParseException {
		/* @bgen(jjtree) ModuleDef */
		LDRAMModuleDef jjtn000 = new LDRAMModuleDef(JJTMODULEDEF);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(56);
			Identifier();
			ModuleStatementList();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Identifier() throws ParseException {
		/* @bgen(jjtree) Identifier */
		LDRAMIdentifier jjtn000 = new LDRAMIdentifier(JJTIDENTIFIER);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		Token t;
		try {
			t = jj_consume_token(IDENTIFIER);
			jjtree.closeNodeScope(jjtn000, true);
			jjtc000 = false;
			{
				jjtn000.getNodeValue().setStringValue(t.image);
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ModuleStatementList() throws ParseException {
		/* @bgen(jjtree) ModuleStatementList */
		LDRAMModuleStatementList jjtn000 = new LDRAMModuleStatementList(JJTMODULESTATEMENTLIST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(54);
			ModuleStatementListPrime();
			jj_consume_token(55);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ModuleStatementListPrime() throws ParseException {
		/* @bgen(jjtree) ModuleStatementListPrime */
		LDRAMModuleStatementListPrime jjtn000 = new LDRAMModuleStatementListPrime(JJTMODULESTATEMENTLISTPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 54:
			case 57:
				ModuleStatement();
				ModuleStatementListPrime();
				break;
			default:
				jj_la1[4] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ModuleStatement() throws ParseException {
		/* @bgen(jjtree) ModuleStatement */
		LDRAMModuleStatement jjtn000 = new LDRAMModuleStatement(JJTMODULESTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 54:
				ModuleStatementList();
				break;
			case 57:
				FunctionDef();
				break;
			default:
				jj_la1[5] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FunctionDef() throws ParseException {
		/* @bgen(jjtree) FunctionDef */
		LDRAMFunctionDef jjtn000 = new LDRAMFunctionDef(JJTFUNCTIONDEF);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(57);
			Type();
			Identifier();
			FormalParameters();
			FunctionStatementList();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Type() throws ParseException {
		/* @bgen(jjtree) Type */
		LDRAMType jjtn000 = new LDRAMType(JJTTYPE);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		Token t;
		try {
			t = jj_consume_token(LANGUAGE_TYPES);
			jjtree.closeNodeScope(jjtn000, true);
			jjtc000 = false;
			{
				jjtn000.getNodeValue().setStringValue(t.image);
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FormalParameters() throws ParseException {
		/* @bgen(jjtree) FormalParameters */
		LDRAMFormalParameters jjtn000 = new LDRAMFormalParameters(JJTFORMALPARAMETERS);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(58);
			FormalParametersPrime();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FormalParametersPrime() throws ParseException {
		/* @bgen(jjtree) FormalParametersPrime */
		LDRAMFormalParametersPrime jjtn000 = new LDRAMFormalParametersPrime(JJTFORMALPARAMETERSPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case LANGUAGE_TYPES:
				FormalParameter();
				FormalParametersDoublePrime();
				break;
			default:
				jj_la1[6] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FormalParameter() throws ParseException {
		/* @bgen(jjtree) FormalParameter */
		LDRAMFormalParameter jjtn000 = new LDRAMFormalParameter(JJTFORMALPARAMETER);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			Type();
			Identifier();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FormalParametersDoublePrime() throws ParseException {
		/* @bgen(jjtree) FormalParametersDoublePrime */
		LDRAMFormalParametersDoublePrime jjtn000 = new LDRAMFormalParametersDoublePrime(JJTFORMALPARAMETERSDOUBLEPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 60:
				jj_consume_token(60);
				FormalParametersPrime();
				break;
			default:
				jj_la1[7] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FunctionStatementList() throws ParseException {
		/* @bgen(jjtree) FunctionStatementList */
		LDRAMFunctionStatementList jjtn000 = new LDRAMFunctionStatementList(JJTFUNCTIONSTATEMENTLIST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(54);
			FunctionStatementListPrime();
			jj_consume_token(55);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FunctionStatementListPrime() throws ParseException {
		/* @bgen(jjtree) FunctionStatementListPrime */
		LDRAMFunctionStatementListPrime jjtn000 = new LDRAMFunctionStatementListPrime(JJTFUNCTIONSTATEMENTLISTPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case IF:
			case WHILE:
			case DO:
			case RETURN:
			case LANGUAGE_TYPES:
			case IDENTIFIER:
			case 54:
				FunctionStatement();
				FunctionStatementListPrime();
				break;
			default:
				jj_la1[8] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FunctionStatement() throws ParseException {
		/* @bgen(jjtree) FunctionStatement */
		LDRAMFunctionStatement jjtn000 = new LDRAMFunctionStatement(JJTFUNCTIONSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 54:
				FunctionStatementList();
				break;
			case IF:
				IfStatement();
				break;
			case WHILE:
				WhileStatement();
				break;
			case DO:
				DoStatement();
				break;
			case RETURN:
			case LANGUAGE_TYPES:
			case IDENTIFIER:
				FunctionStatementPrime();
				jj_consume_token(51);
				break;
			default:
				jj_la1[9] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void IfStatement() throws ParseException {
		/* @bgen(jjtree) IfStatement */
		LDRAMIfStatement jjtn000 = new LDRAMIfStatement(JJTIFSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(IF);
			jj_consume_token(58);
			LogicalOrStatement();
			jj_consume_token(59);
			FunctionStatementList();
			ElseStatement();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void LogicalOrStatement() throws ParseException {
		/* @bgen(jjtree) LogicalOrStatement */
		LDRAMLogicalOrStatement jjtn000 = new LDRAMLogicalOrStatement(JJTLOGICALORSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			LogicalAndStatement();
			LogicalOrPrime();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void LogicalAndStatement() throws ParseException {
		/* @bgen(jjtree) LogicalAndStatement */
		LDRAMLogicalAndStatement jjtn000 = new LDRAMLogicalAndStatement(JJTLOGICALANDSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			EqualityStatement();
			LogicalAndPrime();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void EqualityStatement() throws ParseException {
		/* @bgen(jjtree) EqualityStatement */
		LDRAMEqualityStatement jjtn000 = new LDRAMEqualityStatement(JJTEQUALITYSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			Argument();
			EqualityPrime();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Argument() throws ParseException {
		/* @bgen(jjtree) Argument */
		LDRAMArgument jjtn000 = new LDRAMArgument(JJTARGUMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case NULL:
			case STRING_LITERAL:
			case 61:
			case 71:
			case 72:
			case 74:
			case 75:
				NonNumberConstant();
				break;
			case INTEGER_LITERAL:
			case FLOATING_POINT_LITERAL:
			case IDENTIFIER:
			case 58:
			case 62:
			case 65:
				AddExpr();
				break;
			case 76:
				ArgumentTimeExpr();
				break;
			case 78:
				FrameExpr();
				break;
			default:
				jj_la1[10] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void NonNumberConstant() throws ParseException {
		/* @bgen(jjtree) NonNumberConstant */
		LDRAMNonNumberConstant jjtn000 = new LDRAMNonNumberConstant(JJTNONNUMBERCONSTANT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 61:
				PointConst();
				break;
			case 71:
			case 72:
				TransformConst();
				break;
			case 74:
				RotationConst();
				break;
			case 75:
				ScaleConst();
				break;
			case NULL:
				NullConst();
				break;
			case STRING_LITERAL:
				StringConst();
				break;
			default:
				jj_la1[11] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void PointConst() throws ParseException {
		/* @bgen(jjtree) PointConst */
		LDRAMPointConst jjtn000 = new LDRAMPointConst(JJTPOINTCONST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(61);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(55);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void AddExpr() throws ParseException {
		/* @bgen(jjtree) AddExpr */
		LDRAMAddExpr jjtn000 = new LDRAMAddExpr(JJTADDEXPR);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			MultExpr();
			AddExprPrime();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MultExpr() throws ParseException {
		/* @bgen(jjtree) MultExpr */
		LDRAMMultExpr jjtn000 = new LDRAMMultExpr(JJTMULTEXPR);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			ExponentExpr();
			MultExprPrime();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ExponentExpr() throws ParseException {
		/* @bgen(jjtree) ExponentExpr */
		LDRAMExponentExpr jjtn000 = new LDRAMExponentExpr(JJTEXPONENTEXPR);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			Grouping();
			ExponentExprPrime();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Grouping() throws ParseException {
		/* @bgen(jjtree) Grouping */
		LDRAMGrouping jjtn000 = new LDRAMGrouping(JJTGROUPING);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 58:
				jj_consume_token(58);
				AddExpr();
				jj_consume_token(59);
				break;
			case INTEGER_LITERAL:
			case FLOATING_POINT_LITERAL:
			case IDENTIFIER:
			case 62:
			case 65:
				Atomic();
				break;
			default:
				jj_la1[12] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Atomic() throws ParseException {
		/* @bgen(jjtree) Atomic */
		LDRAMAtomic jjtn000 = new LDRAMAtomic(JJTATOMIC);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case INTEGER_LITERAL:
			case FLOATING_POINT_LITERAL:
			case 62:
				NumConst();
				break;
			case IDENTIFIER:
				IdentifierValue();
				break;
			case 65:
				FunctionCall();
				break;
			default:
				jj_la1[13] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void NumConst() throws ParseException {
		/* @bgen(jjtree) NumConst */
		LDRAMNumConst jjtn000 = new LDRAMNumConst(JJTNUMCONST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 62:
				NegativeNumeric();
				break;
			case INTEGER_LITERAL:
			case FLOATING_POINT_LITERAL:
				Numeric();
				break;
			default:
				jj_la1[14] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void NegativeNumeric() throws ParseException {
		/* @bgen(jjtree) NegativeNumeric */
		LDRAMNegativeNumeric jjtn000 = new LDRAMNegativeNumeric(JJTNEGATIVENUMERIC);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(62);
			Numeric();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Numeric() throws ParseException {
		/* @bgen(jjtree) Numeric */
		LDRAMNumeric jjtn000 = new LDRAMNumeric(JJTNUMERIC);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		Token t;
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case INTEGER_LITERAL:
				t = jj_consume_token(INTEGER_LITERAL);
				jjtree.closeNodeScope(jjtn000, true);
				jjtc000 = false; {
				jjtn000.getNodeValue().setStringValue(t.image);
			}
				break;
			case FLOATING_POINT_LITERAL:
				t = jj_consume_token(FLOATING_POINT_LITERAL);
				jjtree.closeNodeScope(jjtn000, true);
				jjtc000 = false; {
				jjtn000.getNodeValue().setStringValue(t.image);
			}
				break;
			default:
				jj_la1[15] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void IdentifierValue() throws ParseException {
		/* @bgen(jjtree) IdentifierValue */
		LDRAMIdentifierValue jjtn000 = new LDRAMIdentifierValue(JJTIDENTIFIERVALUE);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			IdentifierPath();
			IdentifierValuePrime();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void IdentifierPath() throws ParseException {
		/* @bgen(jjtree) IdentifierPath */
		LDRAMIdentifierPath jjtn000 = new LDRAMIdentifierPath(JJTIDENTIFIERPATH);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			Identifier();
			IdentifierPathPrime();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void IdentifierPathPrime() throws ParseException {
		/* @bgen(jjtree) IdentifierPathPrime */
		LDRAMIdentifierPathPrime jjtn000 = new LDRAMIdentifierPathPrime(JJTIDENTIFIERPATHPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 63:
				jj_consume_token(63);
				IdentifierPath();
				break;
			default:
				jj_la1[16] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void IdentifierValuePrime() throws ParseException {
		/* @bgen(jjtree) IdentifierValuePrime */
		LDRAMIdentifierValuePrime jjtn000 = new LDRAMIdentifierValuePrime(JJTIDENTIFIERVALUEPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 64:
				jj_consume_token(64);
				MethodIdentifier();
				ArgumentList();
				break;
			default:
				jj_la1[17] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MethodIdentifier() throws ParseException {
		/* @bgen(jjtree) MethodIdentifier */
		LDRAMMethodIdentifier jjtn000 = new LDRAMMethodIdentifier(JJTMETHODIDENTIFIER);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			Identifier();
			MethodIdentifierPrime();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MethodIdentifierPrime() throws ParseException {
		/* @bgen(jjtree) MethodIdentifierPrime */
		LDRAMMethodIdentifierPrime jjtn000 = new LDRAMMethodIdentifierPrime(JJTMETHODIDENTIFIERPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 64:
				jj_consume_token(64);
				Identifier();
				break;
			default:
				jj_la1[18] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ArgumentList() throws ParseException {
		/* @bgen(jjtree) ArgumentList */
		LDRAMArgumentList jjtn000 = new LDRAMArgumentList(JJTARGUMENTLIST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(58);
			ArgumentListPrime();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ArgumentListPrime() throws ParseException {
		/* @bgen(jjtree) ArgumentListPrime */
		LDRAMArgumentListPrime jjtn000 = new LDRAMArgumentListPrime(JJTARGUMENTLISTPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case NULL:
			case STRING_LITERAL:
			case INTEGER_LITERAL:
			case FLOATING_POINT_LITERAL:
			case IDENTIFIER:
			case 58:
			case 61:
			case 62:
			case 65:
			case 71:
			case 72:
			case 74:
			case 75:
			case 76:
			case 78:
				Argument();
				ArgumentListDoublePrime();
				break;
			default:
				jj_la1[19] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ArgumentListDoublePrime() throws ParseException {
		/* @bgen(jjtree) ArgumentListDoublePrime */
		LDRAMArgumentListDoublePrime jjtn000 = new LDRAMArgumentListDoublePrime(JJTARGUMENTLISTDOUBLEPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 60:
				jj_consume_token(60);
				Argument();
				ArgumentListDoublePrime();
				break;
			default:
				jj_la1[20] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FunctionCall() throws ParseException {
		/* @bgen(jjtree) FunctionCall */
		LDRAMFunctionCall jjtn000 = new LDRAMFunctionCall(JJTFUNCTIONCALL);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(65);
			MethodIdentifier();
			ArgumentList();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ExponentExprPrime() throws ParseException {
		/* @bgen(jjtree) ExponentExprPrime */
		LDRAMExponentExprPrime jjtn000 = new LDRAMExponentExprPrime(JJTEXPONENTEXPRPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 66:
				PowerOp();
				ExponentExpr();
				break;
			default:
				jj_la1[21] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void PowerOp() throws ParseException {
		/* @bgen(jjtree) PowerOp */
		LDRAMPowerOp jjtn000 = new LDRAMPowerOp(JJTPOWEROP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(66);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MultExprPrime() throws ParseException {
		/* @bgen(jjtree) MultExprPrime */
		LDRAMMultExprPrime jjtn000 = new LDRAMMultExprPrime(JJTMULTEXPRPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 67:
			case 68:
			case 69:
				Multiplier();
				MultExpr();
				break;
			default:
				jj_la1[22] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Multiplier() throws ParseException {
		/* @bgen(jjtree) Multiplier */
		LDRAMMultiplier jjtn000 = new LDRAMMultiplier(JJTMULTIPLIER);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 67:
				MultiplyOp();
				break;
			case 68:
				DivideOp();
				break;
			case 69:
				ModulusOp();
				break;
			default:
				jj_la1[23] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MultiplyOp() throws ParseException {
		/* @bgen(jjtree) MultiplyOp */
		LDRAMMultiplyOp jjtn000 = new LDRAMMultiplyOp(JJTMULTIPLYOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(67);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void DivideOp() throws ParseException {
		/* @bgen(jjtree) DivideOp */
		LDRAMDivideOp jjtn000 = new LDRAMDivideOp(JJTDIVIDEOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(68);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ModulusOp() throws ParseException {
		/* @bgen(jjtree) ModulusOp */
		LDRAMModulusOp jjtn000 = new LDRAMModulusOp(JJTMODULUSOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(69);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void AddExprPrime() throws ParseException {
		/* @bgen(jjtree) AddExprPrime */
		LDRAMAddExprPrime jjtn000 = new LDRAMAddExprPrime(JJTADDEXPRPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 62:
			case 70:
				Adder();
				AddExpr();
				break;
			default:
				jj_la1[24] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Adder() throws ParseException {
		/* @bgen(jjtree) Adder */
		LDRAMAdder jjtn000 = new LDRAMAdder(JJTADDER);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 70:
				AddOp();
				break;
			case 62:
				SubtractOp();
				break;
			default:
				jj_la1[25] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void AddOp() throws ParseException {
		/* @bgen(jjtree) AddOp */
		LDRAMAddOp jjtn000 = new LDRAMAddOp(JJTADDOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(70);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void SubtractOp() throws ParseException {
		/* @bgen(jjtree) SubtractOp */
		LDRAMSubtractOp jjtn000 = new LDRAMSubtractOp(JJTSUBTRACTOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(62);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TransformConst() throws ParseException {
		/* @bgen(jjtree) TransformConst */
		LDRAMTransformConst jjtn000 = new LDRAMTransformConst(JJTTRANSFORMCONST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 71:
				MatrixConst();
				break;
			case 72:
				TransformDataConst();
				break;
			default:
				jj_la1[26] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MatrixConst() throws ParseException {
		/* @bgen(jjtree) MatrixConst */
		LDRAMMatrixConst jjtn000 = new LDRAMMatrixConst(JJTMATRIXCONST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(71);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(55);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TransformDataConst() throws ParseException {
		/* @bgen(jjtree) TransformDataConst */
		LDRAMTransformDataConst jjtn000 = new LDRAMTransformDataConst(JJTTRANSFORMDATACONST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(72);
			Point();
			jj_consume_token(60);
			Rotation();
			jj_consume_token(60);
			Scale();
			jj_consume_token(73);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Point() throws ParseException {
		/* @bgen(jjtree) Point */
		LDRAMPoint jjtn000 = new LDRAMPoint(JJTPOINT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case IDENTIFIER:
				IdentifierValue();
				break;
			case 61:
				PointConst();
				break;
			default:
				jj_la1[27] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Rotation() throws ParseException {
		/* @bgen(jjtree) Rotation */
		LDRAMRotation jjtn000 = new LDRAMRotation(JJTROTATION);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case IDENTIFIER:
				IdentifierValue();
				break;
			case 74:
				RotationConst();
				break;
			default:
				jj_la1[28] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void RotationConst() throws ParseException {
		/* @bgen(jjtree) RotationConst */
		LDRAMRotationConst jjtn000 = new LDRAMRotationConst(JJTROTATIONCONST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(74);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(55);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Scale() throws ParseException {
		/* @bgen(jjtree) Scale */
		LDRAMScale jjtn000 = new LDRAMScale(JJTSCALE);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case IDENTIFIER:
				IdentifierValue();
				break;
			case 75:
				ScaleConst();
				break;
			default:
				jj_la1[29] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ScaleConst() throws ParseException {
		/* @bgen(jjtree) ScaleConst */
		LDRAMScaleConst jjtn000 = new LDRAMScaleConst(JJTSCALECONST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(75);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(55);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void NullConst() throws ParseException {
		/* @bgen(jjtree) NullConst */
		LDRAMNullConst jjtn000 = new LDRAMNullConst(JJTNULLCONST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(NULL);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void StringConst() throws ParseException {
		/* @bgen(jjtree) StringConst */
		LDRAMStringConst jjtn000 = new LDRAMStringConst(JJTSTRINGCONST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		Token t;
		try {
			t = jj_consume_token(STRING_LITERAL);
			jjtree.closeNodeScope(jjtn000, true);
			jjtc000 = false;
			{
				jjtn000.getNodeValue().setStringValue(t.image);
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ArgumentTimeExpr() throws ParseException {
		/* @bgen(jjtree) ArgumentTimeExpr */
		LDRAMArgumentTimeExpr jjtn000 = new LDRAMArgumentTimeExpr(JJTARGUMENTTIMEEXPR);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(76);
			AddExpr();
			TimeExprPrime();
			jj_consume_token(55);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TimeExprPrime() throws ParseException {
		/* @bgen(jjtree) TimeExprPrime */
		LDRAMTimeExprPrime jjtn000 = new LDRAMTimeExprPrime(JJTTIMEEXPRPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 77:
				jj_consume_token(77);
				AddExpr();
				TimeExprDoublePrime();
				break;
			default:
				jj_la1[30] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TimeExprDoublePrime() throws ParseException {
		/* @bgen(jjtree) TimeExprDoublePrime */
		LDRAMTimeExprDoublePrime jjtn000 = new LDRAMTimeExprDoublePrime(JJTTIMEEXPRDOUBLEPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 77:
				jj_consume_token(77);
				AddExpr();
				break;
			default:
				jj_la1[31] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FrameExpr() throws ParseException {
		/* @bgen(jjtree) FrameExpr */
		LDRAMFrameExpr jjtn000 = new LDRAMFrameExpr(JJTFRAMEEXPR);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(78);
			AddExpr();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void EqualityPrime() throws ParseException {
		/* @bgen(jjtree) EqualityPrime */
		LDRAMEqualityPrime jjtn000 = new LDRAMEqualityPrime(JJTEQUALITYPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 72:
			case 73:
			case 79:
			case 80:
			case 81:
			case 82:
			case 83:
			case 84:
				Conditional();
				EqualityStatement();
				break;
			default:
				jj_la1[32] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Conditional() throws ParseException {
		/* @bgen(jjtree) Conditional */
		LDRAMConditional jjtn000 = new LDRAMConditional(JJTCONDITIONAL);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 72:
				LessThanOp();
				break;
			case 73:
				GreaterThanOp();
				break;
			case 79:
				LessThanEqualsOp();
				break;
			case 80:
				GreaterThanEqualsOp();
				break;
			case 81:
			case 82:
				EqualsOp();
				break;
			case 83:
			case 84:
				NotEqualsOp();
				break;
			default:
				jj_la1[33] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void LessThanOp() throws ParseException {
		/* @bgen(jjtree) LessThanOp */
		LDRAMLessThanOp jjtn000 = new LDRAMLessThanOp(JJTLESSTHANOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(72);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void GreaterThanOp() throws ParseException {
		/* @bgen(jjtree) GreaterThanOp */
		LDRAMGreaterThanOp jjtn000 = new LDRAMGreaterThanOp(JJTGREATERTHANOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(73);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void LessThanEqualsOp() throws ParseException {
		/* @bgen(jjtree) LessThanEqualsOp */
		LDRAMLessThanEqualsOp jjtn000 = new LDRAMLessThanEqualsOp(JJTLESSTHANEQUALSOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(79);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void GreaterThanEqualsOp() throws ParseException {
		/* @bgen(jjtree) GreaterThanEqualsOp */
		LDRAMGreaterThanEqualsOp jjtn000 = new LDRAMGreaterThanEqualsOp(JJTGREATERTHANEQUALSOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(80);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void EqualsOp() throws ParseException {
		/* @bgen(jjtree) EqualsOp */
		LDRAMEqualsOp jjtn000 = new LDRAMEqualsOp(JJTEQUALSOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 81:
				jj_consume_token(81);
				break;
			case 82:
				jj_consume_token(82);
				break;
			default:
				jj_la1[34] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void NotEqualsOp() throws ParseException {
		/* @bgen(jjtree) NotEqualsOp */
		LDRAMNotEqualsOp jjtn000 = new LDRAMNotEqualsOp(JJTNOTEQUALSOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 83:
				jj_consume_token(83);
				break;
			case 84:
				jj_consume_token(84);
				break;
			default:
				jj_la1[35] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void LogicalAndPrime() throws ParseException {
		/* @bgen(jjtree) LogicalAndPrime */
		LDRAMLogicalAndPrime jjtn000 = new LDRAMLogicalAndPrime(JJTLOGICALANDPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case AND:
			case 85:
				LogicalAndOp();
				LogicalAndStatement();
				break;
			default:
				jj_la1[36] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void LogicalAndOp() throws ParseException {
		/* @bgen(jjtree) LogicalAndOp */
		LDRAMLogicalAndOp jjtn000 = new LDRAMLogicalAndOp(JJTLOGICALANDOP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case AND:
				jj_consume_token(AND);
				break;
			case 85:
				jj_consume_token(85);
				break;
			default:
				jj_la1[37] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void LogicalOrPrime() throws ParseException {
		/* @bgen(jjtree) LogicalOrPrime */
		LDRAMLogicalOrPrime jjtn000 = new LDRAMLogicalOrPrime(JJTLOGICALORPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case XOR:
			case OR:
			case 86:
				LogicalOr();
				LogicalOrStatement();
				break;
			default:
				jj_la1[38] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void LogicalOr() throws ParseException {
		/* @bgen(jjtree) LogicalOr */
		LDRAMLogicalOr jjtn000 = new LDRAMLogicalOr(JJTLOGICALOR);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case OR:
			case 86:
				LogicalOrOp();
				break;
			case XOR:
				LogicalXorOp();
				break;
			default:
				jj_la1[39] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void LogicalOrOp() throws ParseException {
		/* @bgen(jjtree) LogicalOrOp */
		LDRAMLogicalOrOp jjtn000 = new LDRAMLogicalOrOp(JJTLOGICALOROP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case OR:
				jj_consume_token(OR);
				break;
			case 86:
				jj_consume_token(86);
				break;
			default:
				jj_la1[40] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void LogicalXorOp() throws ParseException {
		/* @bgen(jjtree) LogicalXorOp */
		LDRAMLogicalXorOp jjtn000 = new LDRAMLogicalXorOp(JJTLOGICALXOROP);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(XOR);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ElseStatement() throws ParseException {
		/* @bgen(jjtree) ElseStatement */
		LDRAMElseStatement jjtn000 = new LDRAMElseStatement(JJTELSESTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case ELSE:
				jj_consume_token(ELSE);
				ElseStatementPrime();
				break;
			default:
				jj_la1[41] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ElseStatementPrime() throws ParseException {
		/* @bgen(jjtree) ElseStatementPrime */
		LDRAMElseStatementPrime jjtn000 = new LDRAMElseStatementPrime(JJTELSESTATEMENTPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case IF:
				IfStatement();
				break;
			case 54:
				FunctionStatementList();
				break;
			default:
				jj_la1[42] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void WhileStatement() throws ParseException {
		/* @bgen(jjtree) WhileStatement */
		LDRAMWhileStatement jjtn000 = new LDRAMWhileStatement(JJTWHILESTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(WHILE);
			jj_consume_token(58);
			LogicalOrStatement();
			jj_consume_token(59);
			FunctionStatementList();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void DoStatement() throws ParseException {
		/* @bgen(jjtree) DoStatement */
		LDRAMDoStatement jjtn000 = new LDRAMDoStatement(JJTDOSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(DO);
			FunctionStatementList();
			jj_consume_token(WHILE);
			jj_consume_token(58);
			LogicalOrStatement();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void FunctionStatementPrime() throws ParseException {
		/* @bgen(jjtree) FunctionStatementPrime */
		LDRAMFunctionStatementPrime jjtn000 = new LDRAMFunctionStatementPrime(JJTFUNCTIONSTATEMENTPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case LANGUAGE_TYPES:
			case IDENTIFIER:
				AssignmentStatement();
				break;
			case RETURN:
				ReturnStatement();
				break;
			default:
				jj_la1[43] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void AssignmentStatement() throws ParseException {
		/* @bgen(jjtree) AssignmentStatement */
		LDRAMAssignmentStatement jjtn000 = new LDRAMAssignmentStatement(JJTASSIGNMENTSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case LANGUAGE_TYPES:
				AssignmentWithType();
				break;
			case IDENTIFIER:
				AssignmentWithoutType();
				break;
			default:
				jj_la1[44] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void AssignmentWithType() throws ParseException {
		/* @bgen(jjtree) AssignmentWithType */
		LDRAMAssignmentWithType jjtn000 = new LDRAMAssignmentWithType(JJTASSIGNMENTWITHTYPE);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			Type();
			AssignmentWithoutType();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void AssignmentWithoutType() throws ParseException {
		/* @bgen(jjtree) AssignmentWithoutType */
		LDRAMAssignmentWithoutType jjtn000 = new LDRAMAssignmentWithoutType(JJTASSIGNMENTWITHOUTTYPE);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			IdentifierPath();
			jj_consume_token(82);
			Argument();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ReturnStatement() throws ParseException {
		/* @bgen(jjtree) ReturnStatement */
		LDRAMReturnStatement jjtn000 = new LDRAMReturnStatement(JJTRETURNSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(RETURN);
			Argument();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ClassDef() throws ParseException {
		/* @bgen(jjtree) ClassDef */
		LDRAMClassDef jjtn000 = new LDRAMClassDef(JJTCLASSDEF);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(87);
			Identifier();
			ClassStatementList();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ClassStatementList() throws ParseException {
		/* @bgen(jjtree) ClassStatementList */
		LDRAMClassStatementList jjtn000 = new LDRAMClassStatementList(JJTCLASSSTATEMENTLIST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(54);
			ClassStatementListPrime();
			jj_consume_token(55);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ClassStatementListPrime() throws ParseException {
		/* @bgen(jjtree) ClassStatementListPrime */
		LDRAMClassStatementListPrime jjtn000 = new LDRAMClassStatementListPrime(JJTCLASSSTATEMENTLISTPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 57:
			case 65:
			case 88:
				ClassStatement();
				ClassStatementListPrime();
				break;
			default:
				jj_la1[45] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ClassStatement() throws ParseException {
		/* @bgen(jjtree) ClassStatement */
		LDRAMClassStatement jjtn000 = new LDRAMClassStatement(JJTCLASSSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 65:
				MemberDef();
				break;
			case 88:
				MethodDef();
				break;
			case 57:
				FunctionDef();
				break;
			default:
				jj_la1[46] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MemberDef() throws ParseException {
		/* @bgen(jjtree) MemberDef */
		LDRAMMemberDef jjtn000 = new LDRAMMemberDef(JJTMEMBERDEF);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(65);
			Type();
			Identifier();
			jj_consume_token(51);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MethodDef() throws ParseException {
		/* @bgen(jjtree) MethodDef */
		LDRAMMethodDef jjtn000 = new LDRAMMethodDef(JJTMETHODDEF);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(88);
			Identifier();
			FormalParameters();
			MethodStatementList();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MethodStatementList() throws ParseException {
		/* @bgen(jjtree) MethodStatementList */
		LDRAMMethodStatementList jjtn000 = new LDRAMMethodStatementList(JJTMETHODSTATEMENTLIST);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(54);
			MethodStatementListPrime();
			jj_consume_token(55);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MethodStatementListPrime() throws ParseException {
		/* @bgen(jjtree) MethodStatementListPrime */
		LDRAMMethodStatementListPrime jjtn000 = new LDRAMMethodStatementListPrime(JJTMETHODSTATEMENTLISTPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case INTEGER_LITERAL:
			case FLOATING_POINT_LITERAL:
			case IDENTIFIER:
			case 54:
			case 58:
			case 62:
			case 65:
			case 76:
			case 78:
				MethodStatement();
				MethodStatementListPrime();
				break;
			default:
				jj_la1[47] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void MethodStatement() throws ParseException {
		/* @bgen(jjtree) MethodStatement */
		LDRAMMethodStatement jjtn000 = new LDRAMMethodStatement(JJTMETHODSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 54:
				MethodStatementList();
				break;
			case INTEGER_LITERAL:
			case FLOATING_POINT_LITERAL:
			case IDENTIFIER:
			case 58:
			case 62:
			case 65:
			case 76:
			case 78:
				AnimationStatement();
				break;
			default:
				jj_la1[48] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void AnimationStatement() throws ParseException {
		/* @bgen(jjtree) AnimationStatement */
		LDRAMAnimationStatement jjtn000 = new LDRAMAnimationStatement(JJTANIMATIONSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			TimeExpr();
			AnimationStatementPrime();
			jj_consume_token(51);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TimeExpr() throws ParseException {
		/* @bgen(jjtree) TimeExpr */
		LDRAMTimeExpr jjtn000 = new LDRAMTimeExpr(JJTTIMEEXPR);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case INTEGER_LITERAL:
			case FLOATING_POINT_LITERAL:
			case IDENTIFIER:
			case 58:
			case 62:
			case 65:
				AddExpr();
				TimeExprPrime();
				break;
			case 76:
				ArgumentTimeExpr();
				break;
			case 78:
				FrameExpr();
				break;
			default:
				jj_la1[49] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void AnimationStatementPrime() throws ParseException {
		/* @bgen(jjtree) AnimationStatementPrime */
		LDRAMAnimationStatementPrime jjtn000 = new LDRAMAnimationStatementPrime(JJTANIMATIONSTATEMENTPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case SHIFT:
				ShiftStatement();
				break;
			case ROTATE:
				RotateStatement();
				break;
			case SCALE:
				ScaleStatement();
				break;
			case TRANSFORM:
				TransformStatement();
				break;
			case TRANSLATE:
				TranslateStatement();
				break;
			case SHOW:
				ShowStatement();
				break;
			case HIDE:
				HideStatement();
				break;
			case COLOR:
				ColorStatement();
				break;
			case ADD:
				AddStatement();
				break;
			case REMOVE:
				RemoveStatement();
				break;
			case IDENTIFIER:
				ObjectCallStatement();
				break;
			default:
				jj_la1[50] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ShiftStatement() throws ParseException {
		/* @bgen(jjtree) ShiftStatement */
		LDRAMShiftStatement jjtn000 = new LDRAMShiftStatement(JJTSHIFTSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(SHIFT);
			jj_consume_token(58);
			IdentifierPath();
			jj_consume_token(60);
			Point();
			jj_consume_token(60);
			TimeExpr();
			Absolute();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void Absolute() throws ParseException {
		/* @bgen(jjtree) Absolute */
		LDRAMAbsolute jjtn000 = new LDRAMAbsolute(JJTABSOLUTE);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 60:
				jj_consume_token(60);
				AbsolutePrime();
				break;
			default:
				jj_la1[51] = jj_gen;
				;
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void AbsolutePrime() throws ParseException {
		/* @bgen(jjtree) AbsolutePrime */
		LDRAMAbsolutePrime jjtn000 = new LDRAMAbsolutePrime(JJTABSOLUTEPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(ABSOLUTE);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void RotateStatement() throws ParseException {
		/* @bgen(jjtree) RotateStatement */
		LDRAMRotateStatement jjtn000 = new LDRAMRotateStatement(JJTROTATESTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(ROTATE);
			jj_consume_token(58);
			IdentifierPath();
			jj_consume_token(60);
			Rotation();
			jj_consume_token(60);
			TimeExpr();
			Absolute();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ScaleStatement() throws ParseException {
		/* @bgen(jjtree) ScaleStatement */
		LDRAMScaleStatement jjtn000 = new LDRAMScaleStatement(JJTSCALESTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(SCALE);
			jj_consume_token(58);
			IdentifierPath();
			jj_consume_token(60);
			Scale();
			jj_consume_token(60);
			TimeExpr();
			Absolute();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TransformStatement() throws ParseException {
		/* @bgen(jjtree) TransformStatement */
		LDRAMTransformStatement jjtn000 = new LDRAMTransformStatement(JJTTRANSFORMSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(TRANSFORM);
			jj_consume_token(58);
			IdentifierPath();
			jj_consume_token(60);
			FunctionCall();
			jj_consume_token(60);
			TimeExpr();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TranslateStatement() throws ParseException {
		/* @bgen(jjtree) TranslateStatement */
		LDRAMTranslateStatement jjtn000 = new LDRAMTranslateStatement(JJTTRANSLATESTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(TRANSLATE);
			jj_consume_token(58);
			IdentifierPath();
			jj_consume_token(60);
			TransformData();
			jj_consume_token(60);
			TimeExpr();
			Absolute();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TransformData() throws ParseException {
		/* @bgen(jjtree) TransformData */
		LDRAMTransformData jjtn000 = new LDRAMTransformData(JJTTRANSFORMDATA);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case 71:
			case 72:
				TransformConst();
				break;
			case IDENTIFIER:
				IdentifierValue();
				break;
			default:
				jj_la1[52] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ShowStatement() throws ParseException {
		/* @bgen(jjtree) ShowStatement */
		LDRAMShowStatement jjtn000 = new LDRAMShowStatement(JJTSHOWSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(SHOW);
			jj_consume_token(58);
			IdentifierPath();
			jj_consume_token(60);
			TimeExpr();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void HideStatement() throws ParseException {
		/* @bgen(jjtree) HideStatement */
		LDRAMHideStatement jjtn000 = new LDRAMHideStatement(JJTHIDESTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(HIDE);
			jj_consume_token(58);
			IdentifierPath();
			jj_consume_token(60);
			TimeExpr();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ColorStatement() throws ParseException {
		/* @bgen(jjtree) ColorStatement */
		LDRAMColorStatement jjtn000 = new LDRAMColorStatement(JJTCOLORSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(COLOR);
			jj_consume_token(58);
			IdentifierPath();
			jj_consume_token(60);
			AddExpr();
			jj_consume_token(60);
			TimeExpr();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void AddStatement() throws ParseException {
		/* @bgen(jjtree) AddStatement */
		LDRAMAddStatement jjtn000 = new LDRAMAddStatement(JJTADDSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(ADD);
			jj_consume_token(58);
			IdentifierPath();
			jj_consume_token(60);
			IdentifierPath();
			jj_consume_token(60);
			Identifier();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void RemoveStatement() throws ParseException {
		/* @bgen(jjtree) RemoveStatement */
		LDRAMRemoveStatement jjtn000 = new LDRAMRemoveStatement(JJTREMOVESTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(REMOVE);
			jj_consume_token(58);
			IdentifierPath();
			jj_consume_token(60);
			Identifier();
			jj_consume_token(59);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void ObjectCallStatement() throws ParseException {
		/* @bgen(jjtree) ObjectCallStatement */
		LDRAMObjectCallStatement jjtn000 = new LDRAMObjectCallStatement(JJTOBJECTCALLSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			IdentifierPath();
			jj_consume_token(64);
			MethodIdentifier();
			ArgumentList();
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TopLevelAnimationStatement() throws ParseException {
		/* @bgen(jjtree) TopLevelAnimationStatement */
		LDRAMTopLevelAnimationStatement jjtn000 = new LDRAMTopLevelAnimationStatement(JJTTOPLEVELANIMATIONSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			TimeExpr();
			TopLevelAnimationStatementPrime();
			jj_consume_token(51);
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void TopLevelAnimationStatementPrime() throws ParseException {
		/* @bgen(jjtree) TopLevelAnimationStatementPrime */
		LDRAMTopLevelAnimationStatementPrime jjtn000 = new LDRAMTopLevelAnimationStatementPrime(
				JJTTOPLEVELANIMATIONSTATEMENTPRIME);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			switch ((jj_ntk == -1) ? jj_ntk() : jj_ntk) {
			case SHIFT:
				ShiftStatement();
				break;
			case ROTATE:
				RotateStatement();
				break;
			case SCALE:
				ScaleStatement();
				break;
			case TRANSFORM:
				TransformStatement();
				break;
			case TRANSLATE:
				TranslateStatement();
				break;
			case SHOW:
				ShowStatement();
				break;
			case HIDE:
				HideStatement();
				break;
			case COLOR:
				ColorStatement();
				break;
			case ADD:
				AddStatement();
				break;
			case REMOVE:
				RemoveStatement();
				break;
			case IDENTIFIER:
				ObjectCallStatement();
				break;
			case END:
				EndStatement();
				break;
			default:
				jj_la1[53] = jj_gen;
				jj_consume_token(-1);
				throw new ParseException();
			}
		} catch (Throwable jjte000) {
			if (jjtc000) {
				jjtree.clearNodeScope(jjtn000);
				jjtc000 = false;
			} else {
				jjtree.popNode();
			}
			if (jjte000 instanceof RuntimeException) {
				{
					if (true)
						throw (RuntimeException) jjte000;
				}
			}
			if (jjte000 instanceof ParseException) {
				{
					if (true)
						throw (ParseException) jjte000;
				}
			}
			{
				if (true)
					throw (Error) jjte000;
			}
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	final public void EndStatement() throws ParseException {
		/* @bgen(jjtree) EndStatement */
		LDRAMEndStatement jjtn000 = new LDRAMEndStatement(JJTENDSTATEMENT);
		boolean jjtc000 = true;
		jjtree.openNodeScope(jjtn000);
		try {
			jj_consume_token(END);
		} finally {
			if (jjtc000) {
				jjtree.closeNodeScope(jjtn000, true);
			}
		}
	}

	public LDRAMParserTokenManager token_source;
	SimpleCharStream jj_input_stream;
	public Token token, jj_nt;
	private int jj_ntk;
	private int jj_gen;
	final private int[] jj_la1 = new int[54];
	static private int[] jj_la1_0;
	static private int[] jj_la1_1;
	static private int[] jj_la1_2;
	static {
		jj_la1_0();
		jj_la1_1();
		jj_la1_2();
	}

	private static void jj_la1_0() {
		jj_la1_0 = new int[] { 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x7800, 0x7800, 0x40000, 0x40000, 0x0, 0x0, 0x0,
					0x0, 0x0, 0x0, 0x0, 0x40000, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
					0x0, 0x100000, 0x100000, 0x280000, 0x280000, 0x200000, 0x8000, 0x800, 0x4000, 0x0, 0x0, 0x0, 0x0, 0x0,
					0x0, 0xdf800000, 0x0, 0x0, 0xdfc00000, };
	}

	private static void jj_la1_1() {
		jj_la1_1 = new int[] { 0x300000, 0x300000, 0x47440088, 0x47440088, 0x2400000, 0x2400000, 0x200, 0x10000000,
					0x440200, 0x440200, 0x6404008c, 0x20000004, 0x44040088, 0x40040088, 0x40000088, 0x88, 0x80000000, 0x0,
					0x0, 0x6404008c, 0x10000000, 0x0, 0x0, 0x0, 0x40000000, 0x40000000, 0x0, 0x20040000, 0x40000, 0x40000,
					0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x400000, 0x40200, 0x40200, 0x2000000,
					0x2000000, 0x44440088, 0x44440088, 0x44040088, 0x40003, 0x10000000, 0x40000, 0x40003, };
	}

	private static void jj_la1_2() {
		jj_la1_2 = new int[] { 0x0, 0x0, 0x805002, 0x805002, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x5d82, 0xd80, 0x2, 0x2, 0x0,
					0x0, 0x0, 0x1, 0x1, 0x5d82, 0x0, 0x4, 0x38, 0x38, 0x40, 0x40, 0x180, 0x0, 0x400, 0x800, 0x2000, 0x2000,
					0x1f8300, 0x1f8300, 0x60000, 0x180000, 0x200000, 0x200000, 0x400000, 0x400000, 0x400000, 0x0, 0x0, 0x0,
					0x0, 0x1000002, 0x1000002, 0x5002, 0x5002, 0x5002, 0x0, 0x0, 0x180, 0x0, };
	}

	public LDRAMParser(java.io.InputStream stream) {
		this(stream, null);
	}

	public LDRAMParser(java.io.InputStream stream, String encoding) {
		try {
			jj_input_stream = new SimpleCharStream(stream, encoding, 1, 1);
		} catch (java.io.UnsupportedEncodingException e) {
			throw new RuntimeException(e);
		}
		token_source = new LDRAMParserTokenManager(jj_input_stream);
		token = new Token();
		jj_ntk = -1;
		jj_gen = 0;
		for (int i = 0; i < 54; i++)
			jj_la1[i] = -1;
	}

	public void ReInit(java.io.InputStream stream) {
		ReInit(stream, null);
	}

	public void ReInit(java.io.InputStream stream, String encoding) {
		try {
			jj_input_stream.ReInit(stream, encoding, 1, 1);
		} catch (java.io.UnsupportedEncodingException e) {
			throw new RuntimeException(e);
		}
		token_source.ReInit(jj_input_stream);
		token = new Token();
		jj_ntk = -1;
		jjtree.reset();
		jj_gen = 0;
		for (int i = 0; i < 54; i++)
			jj_la1[i] = -1;
	}

	public LDRAMParser(java.io.Reader stream) {
		jj_input_stream = new SimpleCharStream(stream, 1, 1);
		token_source = new LDRAMParserTokenManager(jj_input_stream);
		token = new Token();
		jj_ntk = -1;
		jj_gen = 0;
		for (int i = 0; i < 54; i++)
			jj_la1[i] = -1;
	}

	public void ReInit(java.io.Reader stream) {
		jj_input_stream.ReInit(stream, 1, 1);
		token_source.ReInit(jj_input_stream);
		token = new Token();
		jj_ntk = -1;
		jjtree.reset();
		jj_gen = 0;
		for (int i = 0; i < 54; i++)
			jj_la1[i] = -1;
	}

	public LDRAMParser(LDRAMParserTokenManager tm) {
		token_source = tm;
		token = new Token();
		jj_ntk = -1;
		jj_gen = 0;
		for (int i = 0; i < 54; i++)
			jj_la1[i] = -1;
	}

	public void ReInit(LDRAMParserTokenManager tm) {
		token_source = tm;
		token = new Token();
		jj_ntk = -1;
		jjtree.reset();
		jj_gen = 0;
		for (int i = 0; i < 54; i++)
			jj_la1[i] = -1;
	}

	final private Token jj_consume_token(int kind) throws ParseException {
		Token oldToken;
		if ((oldToken = token).next != null)
			token = token.next;
		else
			token = token.next = token_source.getNextToken();
		jj_ntk = -1;
		if (token.kind == kind) {
			jj_gen++;
			return token;
		}
		token = oldToken;
		jj_kind = kind;
		throw generateParseException();
	}

	final public Token getNextToken() {
		if (token.next != null)
			token = token.next;
		else
			token = token.next = token_source.getNextToken();
		jj_ntk = -1;
		jj_gen++;
		return token;
	}

	final public Token getToken(int index) {
		Token t = token;
		for (int i = 0; i < index; i++) {
			if (t.next != null)
				t = t.next;
			else
				t = t.next = token_source.getNextToken();
		}
		return t;
	}

	final private int jj_ntk() {
		if ((jj_nt = token.next) == null)
			return (jj_ntk = (token.next = token_source.getNextToken()).kind);
		else
			return (jj_ntk = jj_nt.kind);
	}

	private java.util.List<int[]> jj_expentries = new java.util.ArrayList<>();
	private int[] jj_expentry;
	private int jj_kind = -1;

	public ParseException generateParseException() {
		jj_expentries.clear();
		boolean[] la1tokens = new boolean[89];
		for (int i = 0; i < 89; i++) {
			la1tokens[i] = false;
		}
		if (jj_kind >= 0) {
			la1tokens[jj_kind] = true;
			jj_kind = -1;
		}
		for (int i = 0; i < 54; i++) {
			if (jj_la1[i] == jj_gen) {
				for (int j = 0; j < 32; j++) {
					if ((jj_la1_0[i] & (1 << j)) != 0) {
						la1tokens[j] = true;
					}
					if ((jj_la1_1[i] & (1 << j)) != 0) {
						la1tokens[32 + j] = true;
					}
					if ((jj_la1_2[i] & (1 << j)) != 0) {
						la1tokens[64 + j] = true;
					}
				}
			}
		}
		for (int i = 0; i < 89; i++) {
			if (la1tokens[i]) {
				jj_expentry = new int[1];
				jj_expentry[0] = i;
				jj_expentries.add(jj_expentry);
			}
		}
		int[][] exptokseq = new int[jj_expentries.size()][];
		for (int i = 0; i < jj_expentries.size(); i++) {
			exptokseq[i] = (int[]) jj_expentries.get(i);
		}
		return new ParseException(token, exptokseq, tokenImage);
	}

	final public void enable_tracing() {
	}

	final public void disable_tracing() {
	}

}
