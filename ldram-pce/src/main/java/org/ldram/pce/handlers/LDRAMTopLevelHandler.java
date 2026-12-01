/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce.handlers;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Stack;

import org.ldram.grammar.LDRAMAddStatement;
import org.ldram.grammar.LDRAMArgumentList;
import org.ldram.grammar.LDRAMClassDef;
import org.ldram.grammar.LDRAMColorStatement;
import org.ldram.grammar.LDRAMEndStatement;
import org.ldram.grammar.LDRAMFormalParameter;
import org.ldram.grammar.LDRAMFunctionDef;
import org.ldram.grammar.LDRAMFunctionStatementList;
import org.ldram.grammar.LDRAMHideStatement;
import org.ldram.grammar.LDRAMIdentifier;
import org.ldram.grammar.LDRAMMemberDef;
import org.ldram.grammar.LDRAMMethodDef;
import org.ldram.grammar.LDRAMMethodStatementList;
import org.ldram.grammar.LDRAMModuleDef;
import org.ldram.grammar.LDRAMObjectCallStatement;
import org.ldram.grammar.LDRAMParser;
import org.ldram.grammar.LDRAMRemoveStatement;
import org.ldram.grammar.LDRAMRotateStatement;
import org.ldram.grammar.LDRAMScaleStatement;
import org.ldram.grammar.LDRAMSceneStatement;
import org.ldram.grammar.LDRAMShiftStatement;
import org.ldram.grammar.LDRAMShowStatement;
import org.ldram.grammar.LDRAMTimeExpr;
import org.ldram.grammar.LDRAMTransformStatement;
import org.ldram.grammar.LDRAMTranslateStatement;
import org.ldram.grammar.LDRAMType;
import org.ldram.grammar.LDRAMUseStatement;
import org.ldram.grammar.Node;
import org.ldram.grammar.ParseException;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.semantics.ClassMemberDefinition;
import org.ldram.pce.semantics.Context;
import org.ldram.pce.semantics.FormalParameter;
import org.ldram.pce.semantics.LDRAMClass;
import org.ldram.pce.semantics.LDRAMModule;

public class LDRAMTopLevelHandler {

	private Context context;
	private LDRAMExpressionHandler expressionHandler;
	private LDRAMMethodHandler topLevelMethodHandler;
	private static final Map<Class<?>, Method> methodMap;
	private Stack<LDRAMModule> moduleDefinitionStack = new Stack<LDRAMModule>();
	private File workingDirectory;

	static {
		methodMap = new java.util.HashMap<Class<?>, Method>();
		Class<LDRAMTopLevelHandler> aClass = LDRAMTopLevelHandler.class;
		for (Method method : aClass.getMethods()) {
			if ("handleNode".equals(method.getName()) && method.getParameterTypes().length == 1) {
				Class<?> parameterType = method.getParameterTypes()[0];
				methodMap.put(parameterType, method);
			}
		}
	}

	public LDRAMTopLevelHandler(Context context) {
		super();
		this.context = context;
		expressionHandler = new LDRAMExpressionHandler(context);
		topLevelMethodHandler = new LDRAMMethodHandler(context);
	}

	public void interpretFile(File aFile) throws IOException, ParseException, InterpreterRuntimeException {
		workingDirectory = aFile.getParentFile();
		Node aNode = LDRAMParser.parseInput(new FileInputStream(aFile));
		this.dispatchNode(aNode);
	}

	public void dispatchNode(Node aNode) throws InterpreterRuntimeException {
		try {
			Class<? extends Node> paramClass = aNode.getClass();

			Method aMethod = methodMap.get(paramClass);
			if (aMethod == null) {
				int count = aNode.jjtGetNumChildren();

				for (int index = 0; index < count; index++) {
					this.dispatchNode(aNode.jjtGetChild(index));
				}
			} else {
				aMethod.invoke(this, new Object[] { aNode });
			}
		} catch (InvocationTargetException e) {
			if (e.getTargetException() instanceof InterpreterRuntimeException) {
				throw (InterpreterRuntimeException) e.getTargetException();
			} else {
				throw new InterpreterRuntimeException(e.getTargetException());
			}
		} catch (InterpreterRuntimeException ire) {
			throw ire;
		} catch (Exception e) {
			throw new InterpreterRuntimeException(e);
		}
	}

	public void handleNode(LDRAMUseStatement node) throws InterpreterRuntimeException {
		try {
			// Strip quotes!!!
			String fileName = node.getNodeValue().getStringValue();
			if (fileName.startsWith("\"") && fileName.endsWith("\"")) {
				fileName = fileName.substring(1, fileName.length() - 1);
			}
			File aFile = new File(workingDirectory, fileName);
			Node aNode = LDRAMParser.parseInput(new FileInputStream(aFile));
			this.dispatchNode(aNode);
		} catch (IOException e) {
			throw new InterpreterRuntimeException(e);
		} catch (ParseException e) {
			throw new InterpreterRuntimeException(e);
		}
	}

	public void handleNode(LDRAMSceneStatement node) throws InterpreterRuntimeException {
		try {
			// Strip quotes!!!
			String fileName = node.getNodeValue().getStringValue();
			if (fileName.startsWith("\"") && fileName.endsWith("\"")) {
				fileName = fileName.substring(1, fileName.length() - 1);
			}
			context.getScene().loadScene(context.getScriptDirectory(), fileName);
		} catch (IOException e) {
			throw new InterpreterRuntimeException(e);
		}
	}

	public void handleNode(LDRAMTimeExpr node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMShiftStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMTranslateStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMRotateStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMScaleStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMTransformStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMShowStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMHideStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMColorStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMObjectCallStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMAddStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMRemoveStatement node) throws InterpreterRuntimeException {
		this.topLevelMethodHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMFunctionDef node) throws InterpreterRuntimeException {
		LDRAMType typeNode = (LDRAMType) node.jjtGetChild(0);
		String typeName = typeNode.getNodeValue().getStringValue();

		LDRAMIdentifier id = (LDRAMIdentifier) node.jjtGetChild(1);
		String functionName = id.getNodeValue().getStringValue();

		this.context.newFormalParameterList();
		this.dispatchNode(node.jjtGetChild(2));
		java.util.List<FormalParameter> paramList = this.context.popParameterList();
		LDRAMFunctionStatementList functionStatementList = (LDRAMFunctionStatementList) node.jjtGetChild(3);

		if (this.moduleDefinitionStack.isEmpty()) {
			context.registerFunction(new LDRAMFunctionHandler(typeName, functionName, paramList, functionStatementList));
		} else {
			this.moduleDefinitionStack.peek()
					.registerFunction(new LDRAMFunctionHandler(typeName, functionName, paramList, functionStatementList));
		}
	}

	public void handleNode(LDRAMFormalParameter node) throws InterpreterRuntimeException {
		LDRAMType type = (LDRAMType) node.jjtGetChild(0);
		LDRAMIdentifier id = (LDRAMIdentifier) node.jjtGetChild(1);

		String typeName = type.getNodeValue().getStringValue();
		String parameterName = id.getNodeValue().getStringValue();

		this.context.addFormalParameter(new FormalParameter(typeName, parameterName));
	}

	public void handleNode(LDRAMArgumentList node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMEndStatement node) throws InterpreterRuntimeException {
		context.setEndFrame(context.getOpHandler().pop().getLongValue());
	}

	public void handleNode(LDRAMClassDef node) throws InterpreterRuntimeException {
		LDRAMClass aClass = new LDRAMClass();
		this.moduleDefinitionStack.push(aClass);
		LDRAMIdentifier id = (LDRAMIdentifier) node.jjtGetChild(0);
		aClass.setName(id.getNodeValue().getStringValue());
		this.dispatchNode(node.jjtGetChild(1));
		this.moduleDefinitionStack.pop();
		this.context.registerClass(aClass);
	}

	public void handleNode(LDRAMModuleDef node) throws InterpreterRuntimeException {
		LDRAMModule aModule = new LDRAMModule();
		this.moduleDefinitionStack.push(aModule);
		LDRAMIdentifier id = (LDRAMIdentifier) node.jjtGetChild(0);
		aModule.setName(id.getNodeValue().getStringValue());
		this.dispatchNode(node.jjtGetChild(1));
		this.moduleDefinitionStack.pop();
		this.context.registerModule(aModule);
	}

	public void handleNode(LDRAMMemberDef node) throws InterpreterRuntimeException {
		LDRAMClass aClass;
		try {
			aClass = (LDRAMClass) this.moduleDefinitionStack.peek();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Attempt to identify a member in a module.");
		}
		LDRAMType type = (LDRAMType) node.jjtGetChild(0);
		LDRAMIdentifier id = (LDRAMIdentifier) node.jjtGetChild(1);
		aClass.registerMember(
				new ClassMemberDefinition(type.getNodeValue().getStringValue(), id.getNodeValue().getStringValue()));
	}

	public void handleNode(LDRAMMethodDef node) throws InterpreterRuntimeException {
		LDRAMClass aClass;
		try {
			aClass = (LDRAMClass) this.moduleDefinitionStack.peek();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Attempt to identify a member in a module.");
		}
		LDRAMIdentifier id = (LDRAMIdentifier) node.jjtGetChild(0);
		this.context.newFormalParameterList();
		this.dispatchNode(node.jjtGetChild(1));
		java.util.List<FormalParameter> paramList = this.context.popParameterList();
		LDRAMMethodStatementList methodStatementList = (LDRAMMethodStatementList) node.jjtGetChild(2);
		aClass.registerMethod(new LDRAMMethodHandler(id.getNodeValue().getStringValue(), paramList, methodStatementList));
	}
}
