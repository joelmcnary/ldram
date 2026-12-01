/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce.handlers;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.util.Value;
import org.ldram.grammar.LDRAMAddExprPrime;
import org.ldram.grammar.LDRAMAddOp;
import org.ldram.grammar.LDRAMArgumentListDoublePrime;
import org.ldram.grammar.LDRAMArgumentListPrime;
import org.ldram.grammar.LDRAMArgumentTimeExpr;
import org.ldram.grammar.LDRAMDivideOp;
import org.ldram.grammar.LDRAMEqualityPrime;
import org.ldram.grammar.LDRAMEqualsOp;
import org.ldram.grammar.LDRAMExponentExprPrime;
import org.ldram.grammar.LDRAMFrameExpr;
import org.ldram.grammar.LDRAMGreaterThanEqualsOp;
import org.ldram.grammar.LDRAMGreaterThanOp;
import org.ldram.grammar.LDRAMIdentifier;
import org.ldram.grammar.LDRAMIdentifierValue;
import org.ldram.grammar.LDRAMIdentifierValuePrime;
import org.ldram.grammar.LDRAMLessThanEqualsOp;
import org.ldram.grammar.LDRAMLessThanOp;
import org.ldram.grammar.LDRAMLogicalAndOp;
import org.ldram.grammar.LDRAMLogicalAndPrime;
import org.ldram.grammar.LDRAMLogicalOrOp;
import org.ldram.grammar.LDRAMLogicalOrPrime;
import org.ldram.grammar.LDRAMLogicalXorOp;
import org.ldram.grammar.LDRAMMatrixConst;
import org.ldram.grammar.LDRAMMethodIdentifier;
import org.ldram.grammar.LDRAMMethodIdentifierPrime;
import org.ldram.grammar.LDRAMModulusOp;
import org.ldram.grammar.LDRAMMultExprPrime;
import org.ldram.grammar.LDRAMMultiplyOp;
import org.ldram.grammar.LDRAMNegativeNumeric;
import org.ldram.grammar.LDRAMNotEqualsOp;
import org.ldram.grammar.LDRAMNullConst;
import org.ldram.grammar.LDRAMNumeric;
import org.ldram.grammar.LDRAMPointConst;
import org.ldram.grammar.LDRAMPowerOp;
import org.ldram.grammar.LDRAMRotationConst;
import org.ldram.grammar.LDRAMScaleConst;
import org.ldram.grammar.LDRAMStringConst;
import org.ldram.grammar.LDRAMSubtractOp;
import org.ldram.grammar.LDRAMTimeExpr;
import org.ldram.grammar.LDRAMTimeExprDoublePrime;
import org.ldram.grammar.LDRAMTimeExprPrime;
import org.ldram.grammar.LDRAMTransformDataConst;
import org.ldram.grammar.Node;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.semantics.BinaryOperation;
import org.ldram.pce.semantics.Context;
import org.ldram.pce.semantics.IdentifierPath;
import org.ldram.pce.semantics.MethodPath;
import org.ldram.pce.semantics.TimeFunction;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LDRAMExpressionHandler {

	private Context context;
	private static final Map<Class<?>, Method> methodMap;

	static {
		methodMap = new java.util.HashMap<Class<?>, Method>();
		Class<LDRAMExpressionHandler> aClass = LDRAMExpressionHandler.class;
		for (Method method : aClass.getMethods()) {
			if ("handleNode".equals(method.getName()) && method.getParameterTypes().length == 1) {
				Class<?> parameterType = method.getParameterTypes()[0];
				methodMap.put(parameterType, method);
			}
		}
	}

	public LDRAMExpressionHandler(Context context) {
		this.context = context;
	}

	public void dispatchNode(Node aNode) throws InterpreterRuntimeException {
		try {
			Class<? extends Node> paramClass = aNode.getClass();

			log.trace("Expression: {}", paramClass.getName());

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

	public void handleNode(LDRAMAddExprPrime node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();
		if (count > 0) {
			for (int index = 0; index < count; index++) {
				this.dispatchNode(node.jjtGetChild(index));
			}
			context.getOpHandler().evaluate();
		}
	}

	public void handleNode(LDRAMAddOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.ADD);
	}

	public void handleNode(LDRAMDivideOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.DIVIDE);
	}

	public void handleNode(LDRAMExponentExprPrime node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();
		if (count > 0) {
			for (int index = 0; index < count; index++) {
				this.dispatchNode(node.jjtGetChild(index));
			}
			context.getOpHandler().evaluate();
		}
	}

	public void handleNode(LDRAMModulusOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.MODULUS);
	}

	public void handleNode(LDRAMMultExprPrime node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();
		if (count > 0) {
			for (int index = 0; index < count; index++) {
				this.dispatchNode(node.jjtGetChild(index));
			}
			context.getOpHandler().evaluate();
		}
	}

	public void handleNode(LDRAMMultiplyOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.MULTIPLY);
	}

	public void handleNode(LDRAMNegativeNumeric node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();

		for (int index = 0; index < count; index++) {
			this.dispatchNode(node.jjtGetChild(index));
		}
		Value v = context.getOpHandler().pop();
		double d = v.getDoubleValue();
		d *= -1;
		v.setDoubleValue(d);
		context.getOpHandler().push(v);
	}

	public void handleNode(LDRAMNumeric node) throws InterpreterRuntimeException {
		Value v = node.getNodeValue();
		context.getOpHandler().push(v);
	}

	public void handleNode(LDRAMPowerOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.POWER);
	}

	public void handleNode(LDRAMSubtractOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.SUBTRACT);
	}

	public void handleNode(LDRAMLessThanOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.LESS_THAN);
	}

	public void handleNode(LDRAMGreaterThanOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.GREATER_THAN);
	}

	public void handleNode(LDRAMLessThanEqualsOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.LESS_THAN_EQUALS);
	}

	public void handleNode(LDRAMGreaterThanEqualsOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.GREATER_THAN_EQUALS);
	}

	public void handleNode(LDRAMEqualsOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.EQUALS);
	}

	public void handleNode(LDRAMNotEqualsOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.NOT_EQUALS);
	}

	public void handleNode(LDRAMLogicalAndOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.LOGICAL_AND);
	}

	public void handleNode(LDRAMLogicalOrOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.LOGICAL_OR);
	}

	public void handleNode(LDRAMLogicalXorOp node) throws InterpreterRuntimeException {
		context.getOpHandler().push(BinaryOperation.LOGICAL_XOR);
	}

	public void handleNode(LDRAMTimeExpr node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();
		Node n = node.jjtGetChild(0);
		if ((n instanceof LDRAMFrameExpr) || (n instanceof LDRAMArgumentTimeExpr)) {
			// If the frame is specified explicitly, or if we are a
			// LDRAMArgumentTime
			this.dispatchNode(n);
		} else {
			// Otherwise, the frame is seconds-based
			context.getTimeFunctionStack().push(new TimeFunction(context.getFramesPerSecond()));
			this.dispatchNode(n);
			context.getTimeFunctionStack().peek().addTime(context.getOpHandler().pop().getDoubleValue());
			// If there's more to the time, process it
			for (int index = 1; index < count; index++) {
				this.dispatchNode(node.jjtGetChild(index));
			}

			// Set the frame number onto the stack.
			Value v = new Value();
			v.setLongValue(context.getTimeFunctionStack().pop().getFrame());
			context.getOpHandler().push(v);
		}
	}

	public void handleNode(LDRAMArgumentTimeExpr node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();
		Node n = node.jjtGetChild(0);
		context.getTimeFunctionStack().push(new TimeFunction(context.getFramesPerSecond()));
		this.dispatchNode(n);
		context.getTimeFunctionStack().peek().addTime(context.getOpHandler().pop().getDoubleValue());
		// If there's more to the time, process it
		for (int index = 1; index < count; index++) {
			this.dispatchNode(node.jjtGetChild(index));
		}

		// Set the frame number onto the stack.
		Value v = new Value();
		v.setLongValue(context.getTimeFunctionStack().pop().getFrame());
		context.getOpHandler().push(v);
	}

	public void handleNode(LDRAMFrameExpr node) throws InterpreterRuntimeException {
		context.getTimeFunctionStack().push(new TimeFunction(context.getFramesPerSecond()));
		for (int index = 0; index < node.jjtGetNumChildren(); index++) {
			this.dispatchNode(node.jjtGetChild(index));
		}
		Value v = context.getOpHandler().pop();
		context.getTimeFunctionStack().peek().setFrame(((Long) v.getValueAs(Long.class)));
		v = new Value();
		v.setLongValue(context.getTimeFunctionStack().pop().getFrame());
		context.getOpHandler().push(v);
	}

	public void handleNode(LDRAMTimeExprPrime node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();
		if (count > 0) {
			// Fist node is an add-expr
			Node n = node.jjtGetChild(0);
			this.dispatchNode(n);
			context.getTimeFunctionStack().peek().addTime(context.getOpHandler().pop().getDoubleValue());

			// If there's a double-prime, process it.
			for (int index = 1; index < count; index++) {
				this.dispatchNode(node.jjtGetChild(index));
			}
		}
	}

	public void handleNode(LDRAMTimeExprDoublePrime node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();
		if (count > 0) {
			this.dispatchNode(node.jjtGetChild(0));
			context.getTimeFunctionStack().peek().addTime(this.context.getOpHandler().pop().getDoubleValue());
		}
	}

	public void handleNode(LDRAMPointConst node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();

		for (int index = 0; index < count; index++) {
			this.dispatchNode(node.jjtGetChild(index));
		}

		// Pop things off the stack backwards
		double z = context.getOpHandler().pop().getDoubleValue();
		double y = context.getOpHandler().pop().getDoubleValue();
		double x = context.getOpHandler().pop().getDoubleValue();

		ThreeDPoint p = new ThreeDPoint(x, y, z);
		Value v = new Value();
		v.setValue(p);
		context.getOpHandler().push(v);
	}

	public void handleNode(LDRAMMatrixConst node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();

		for (int index = 0; index < count; index++) {
			this.dispatchNode(node.jjtGetChild(index));
		}

		// Pop things off the stack backwards
		double t33 = context.getOpHandler().pop().getDoubleValue();
		double t32 = context.getOpHandler().pop().getDoubleValue();
		double t31 = context.getOpHandler().pop().getDoubleValue();
		double t23 = context.getOpHandler().pop().getDoubleValue();
		double t22 = context.getOpHandler().pop().getDoubleValue();
		double t21 = context.getOpHandler().pop().getDoubleValue();
		double t13 = context.getOpHandler().pop().getDoubleValue();
		double t12 = context.getOpHandler().pop().getDoubleValue();
		double t11 = context.getOpHandler().pop().getDoubleValue();
		double oz = context.getOpHandler().pop().getDoubleValue();
		double oy = context.getOpHandler().pop().getDoubleValue();
		double ox = context.getOpHandler().pop().getDoubleValue();

		ThreeDPoint origin = new ThreeDPoint(ox, oy, oz);
		TransformationMatrix matrix = new TransformationMatrix(origin, t11, t12, t13, t21, t22, t23, t31, t32, t33);

		Value v = new Value();
		v.setValue(matrix);
		context.getOpHandler().push(v);

	}

	public void handleNode(LDRAMNullConst node) throws InterpreterRuntimeException {
		context.getOpHandler().push(new Value());
	}

	public void handleNode(LDRAMTransformDataConst node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();

		for (int index = 0; index < count; index++) {
			this.dispatchNode(node.jjtGetChild(index));
		}

		// Pop things off the stack backwards
		ScaleData scale = (ScaleData) context.getOpHandler().pop().getObjectValue();
		RotationData rotation = (RotationData) context.getOpHandler().pop().getObjectValue();
		ThreeDPoint point = (ThreeDPoint) context.getOpHandler().pop().getObjectValue();

		TransformationData data = new TransformationData(point, rotation, scale);

		Value v = new Value();
		v.setValue(data);
		context.getOpHandler().push(v);

	}

	public void handleNode(LDRAMIdentifierValue node) throws InterpreterRuntimeException {
		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		context.evaluateIdentifierPath();
		this.dispatchNode(node.jjtGetChild(1));
	}

	public void handleNode(LDRAMIdentifierValuePrime node) throws InterpreterRuntimeException {
		if (node.jjtGetNumChildren() > 0) {
			Value v = context.getOpHandler().pop();
			Object o = v.getObjectValue();
			context.pushNewMethodIdentifierPath();
			this.dispatchNode(node.jjtGetChild(0));
			MethodPath method = new MethodPath(context.popMethodIdentifierPath());
			context.pushNewArgumentList();
			this.dispatchNode(node.jjtGetChild(1));
			List<Value> argumentList = context.popArgumentList();
			Value retValue = method.invoke(o, argumentList, context);
			context.getOpHandler().push(retValue);
		}
	}

	public void handleNode(LDRAMMethodIdentifier node) throws InterpreterRuntimeException {
		LDRAMIdentifier id = (LDRAMIdentifier) node.jjtGetChild(0);
		context.addMethodIdentifier(id.getNodeValue().getStringValue());
		this.dispatchNode(node.jjtGetChild(1));
	}

	public void handleNode(LDRAMMethodIdentifierPrime node) throws InterpreterRuntimeException {
		if (node.jjtGetNumChildren() > 0) {
			LDRAMIdentifier id = (LDRAMIdentifier) node.jjtGetChild(0);
			context.addMethodIdentifier(id.getNodeValue().getStringValue());
		}
	}

	public void handleNode(LDRAMRotationConst node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();

		for (int index = 0; index < count; index++) {
			this.dispatchNode(node.jjtGetChild(index));
		}

		// Pop things off the stack backwards
		double roll = context.getOpHandler().pop().getDoubleValue();
		double yaw = context.getOpHandler().pop().getDoubleValue();
		double pitch = context.getOpHandler().pop().getDoubleValue();

		RotationData p = new RotationData(pitch, yaw, roll);
		Value v = new Value();
		v.setValue(p);
		context.getOpHandler().push(v);
	}

	public void handleNode(LDRAMScaleConst node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();

		for (int index = 0; index < count; index++) {
			this.dispatchNode(node.jjtGetChild(index));
		}

		// Pop things off the stack backwards
		double z = context.getOpHandler().pop().getDoubleValue();
		double y = context.getOpHandler().pop().getDoubleValue();
		double x = context.getOpHandler().pop().getDoubleValue();

		ScaleData p = new ScaleData(x, y, z);
		Value v = new Value();
		v.setValue(p);
		context.getOpHandler().push(v);
	}

	public void handleNode(LDRAMStringConst node) throws InterpreterRuntimeException {
		String value = node.getNodeValue().getStringValue();
		if (value.startsWith("\"") && value.endsWith("\"")) {
			value = value.substring(1, value.length() - 1);
		}
		Value opVal = new Value();
		opVal.setStringValue(value);
		context.getOpHandler().push(opVal);
	}

	public void handleNode(LDRAMIdentifier node) throws InterpreterRuntimeException {
		String identifierName = node.getNodeValue().getStringValue();
		context.getIdentifierPathStack().peek().addIdentifier(identifierName);
	}

	public void handleNode(LDRAMLogicalOrPrime node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();
		if (count > 0) {
			Value shortCircuitValue = context.getOpHandler().peek();
			if (!shortCircuitValue.getBooleanValue()) {
				for (int index = 0; index < count; index++) {
					this.dispatchNode(node.jjtGetChild(index));
				}
				context.getOpHandler().evaluate();
			}
		}
	}

	public void handleNode(LDRAMLogicalAndPrime node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();
		if (count > 0) {
			Value shortCircuitValue = context.getOpHandler().peek();
			if (shortCircuitValue.getBooleanValue()) {
				for (int index = 0; index < count; index++) {
					this.dispatchNode(node.jjtGetChild(index));
				}
				context.getOpHandler().evaluate();
			}
		}
	}

	public void handleNode(LDRAMEqualityPrime node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();
		if (count > 0) {
			for (int index = 0; index < count; index++) {
				this.dispatchNode(node.jjtGetChild(index));
			}
			context.getOpHandler().evaluate();
		}
	}

	public void handleNode(LDRAMArgumentListPrime node) throws InterpreterRuntimeException {
		this.processArgumentList(node);
	}

	private void processArgumentList(Node node) throws InterpreterRuntimeException {
		if (node.jjtGetNumChildren() > 0) {
			// process the argument
			this.dispatchNode(node.jjtGetChild(0));
			Value argValue = context.getOpHandler().pop();
			this.context.addArgument(argValue);

			// Process the double-prime
			this.dispatchNode(node.jjtGetChild(1));
		}
	}

	public void handleNode(LDRAMArgumentListDoublePrime node) throws InterpreterRuntimeException {
		this.processArgumentList(node);
	}
}
