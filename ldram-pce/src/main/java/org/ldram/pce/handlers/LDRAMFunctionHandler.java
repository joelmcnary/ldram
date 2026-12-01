/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce.handlers;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import org.ldram.common.util.Value;
import org.ldram.grammar.LDRAMAddExpr;
import org.ldram.grammar.LDRAMArgument;
import org.ldram.grammar.LDRAMAssignmentWithoutType;
import org.ldram.grammar.LDRAMDoStatement;
import org.ldram.grammar.LDRAMFunctionStatementList;
import org.ldram.grammar.LDRAMIdentifier;
import org.ldram.grammar.LDRAMIfStatement;
import org.ldram.grammar.LDRAMLogicalOrStatement;
import org.ldram.grammar.LDRAMNumConst;
import org.ldram.grammar.LDRAMPoint;
import org.ldram.grammar.LDRAMPointConst;
import org.ldram.grammar.LDRAMReturnStatement;
import org.ldram.grammar.LDRAMRotation;
import org.ldram.grammar.LDRAMRotationConst;
import org.ldram.grammar.LDRAMScale;
import org.ldram.grammar.LDRAMScaleConst;
import org.ldram.grammar.LDRAMTimeExpr;
import org.ldram.grammar.LDRAMWhileStatement;
import org.ldram.grammar.Node;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.semantics.Context;
import org.ldram.pce.semantics.FormalParameter;
import org.ldram.pce.semantics.IdentifierPath;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LDRAMFunctionHandler {
	private String typeName;
	private String functionName;
	private List<FormalParameter> paramList;
	private LDRAMFunctionStatementList functionStatementList;

	private LDRAMExpressionHandler expressionHandler;
	private Context context;
	private Value value;

	private static final Map<Class<?>, Method> methodMap;

	static {
		methodMap = new java.util.HashMap<Class<?>, Method>();
		Class<LDRAMFunctionHandler> aClass = LDRAMFunctionHandler.class;
		for (Method method : aClass.getMethods()) {
			if ("handleNode".equals(method.getName()) && method.getParameterTypes().length == 1) {
				Class<?> parameterType = method.getParameterTypes()[0];
				methodMap.put(parameterType, method);
			}
		}
	}

	public LDRAMFunctionHandler(String typeName, String functionName,
			List<FormalParameter> paramList,
			LDRAMFunctionStatementList functionStatementList) {

		this.typeName = typeName;
		this.functionName = functionName;
		this.paramList = paramList;
		this.functionStatementList = functionStatementList;
	}

	public void debugObjectValue(String objectName) {
		log.debug("LDRAM: {}-->{} ::= {}", functionName, objectName, context.getHeap().get(objectName));
	}

	public void debug(String message) {
		log.debug("LDRAM: {}-->{}", functionName, message);
	}

	/**
	 * @return the typeName
	 */
	public String getTypeName() {
		return typeName;
	}

	/**
	 * @param typeName the typeName to set
	 */
	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}

	/**
	 * @return the functionName
	 */
	public String getFunctionName() {
		return functionName;
	}

	/**
	 * @param functionName the functionName to set
	 */
	public void setFunctionName(String functionName) {
		this.functionName = functionName;
	}

	public int getParameterCount() {
		return paramList.size();
	}

	public FormalParameter getParameter(int index) {
		return paramList.get(index);
	}

	public Value run(Context context) throws InterpreterRuntimeException {
		this.value = null;
		this.context = context;
		expressionHandler = new LDRAMExpressionHandler(context);
		this.dispatchNode(functionStatementList);
		if (value == null) {
			if (this.context.getOpHandler().isEmpty()) {
				return null;
			} else {
				return this.context.getOpHandler().pop();
			}
		} else {
			return value;
		}
	}

	public void dispatchNode(Node aNode) throws InterpreterRuntimeException {
		try {
			// If we have a return value, stop evaluating the function
			if (value != null) {
				return;
			}
			Class<? extends Node> paramClass = aNode.getClass();

			// System.out.println("Function: " + paramClass.getName());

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

	public void handleNode(LDRAMIfStatement node) throws InterpreterRuntimeException {
		this.dispatchNode(node.jjtGetChild(0));
		if (context.getOpHandler().pop().getBooleanValue()) {
			this.dispatchNode(node.jjtGetChild(1));
		} else {
			this.dispatchNode(node.jjtGetChild(2));
		}
	}

	public void handleNode(LDRAMWhileStatement node) throws InterpreterRuntimeException {
		while (this.value == null) {
			this.dispatchNode(node.jjtGetChild(0));
			if (context.getOpHandler().pop().getBooleanValue()) {
				this.dispatchNode(node.jjtGetChild(1));
			} else {
				break;
			}
		}
	}

	public void handleNode(LDRAMDoStatement node) throws InterpreterRuntimeException {
		while (this.value == null) {
			this.dispatchNode(node.jjtGetChild(0));
			this.dispatchNode(node.jjtGetChild(1));
			if (!context.getOpHandler().pop().getBooleanValue()) {
				break;
			}
		}
	}

	public void handleNode(LDRAMLogicalOrStatement node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMIdentifier node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMTimeExpr node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMAddExpr node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMNumConst node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMArgument node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMPointConst node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMPoint node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMRotation node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMRotationConst node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMScale node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMScaleConst node) throws InterpreterRuntimeException {
		this.expressionHandler.dispatchNode(node);
	}

	public void handleNode(LDRAMReturnStatement node) throws InterpreterRuntimeException {
		this.dispatchNode(node.jjtGetChild(0));
		value = context.getOpHandler().pop();
	}

	public void handleNode(LDRAMAssignmentWithoutType node) throws InterpreterRuntimeException {
		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		IdentifierPath path = context.getIdentifierPathStack().pop();
		this.dispatchNode(node.jjtGetChild(1));
		Value valueToAssign = this.context.getOpHandler().pop();
		path.assignValue(context, valueToAssign, context.getFrameContext());
	}
}
