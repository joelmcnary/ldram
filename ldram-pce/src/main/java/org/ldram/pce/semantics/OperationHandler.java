/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.semantics;

import java.util.Stack;

import org.ldram.common.util.Value;

public class OperationHandler {

	private Stack<Value> valueStack = new Stack<Value>();

	private Stack<BinaryOperation> opStack = new Stack<BinaryOperation>();

	public Value evaluate() {
		Value v2 = valueStack.pop();
		Value v1 = valueStack.pop();
		BinaryOperation binOp = opStack.pop();

		Value retVal = new Value();
		switch (binOp) {
		case ADD:
			retVal.setDoubleValue(v1.getDoubleValue() + v2.getDoubleValue());
			break;

		case SUBTRACT:
			retVal.setDoubleValue(v1.getDoubleValue() - v2.getDoubleValue());
			break;

		case MULTIPLY:
			retVal.setDoubleValue(v1.getDoubleValue() * v2.getDoubleValue());
			break;

		case DIVIDE:
			retVal.setDoubleValue(v1.getDoubleValue() / v2.getDoubleValue());
			break;

		case MODULUS:
			retVal.setDoubleValue(v1.getDoubleValue() % v2.getDoubleValue());
			break;

		case POWER:
			retVal.setDoubleValue(Math.pow(v1.getDoubleValue(), v2.getDoubleValue()));
			break;

		case LESS_THAN:
			retVal.setBooleanValue(v1.getDoubleValue() < v2.getDoubleValue());
			break;

		case GREATER_THAN:
			retVal.setBooleanValue(v1.getDoubleValue() > v2.getDoubleValue());
			break;

		case LESS_THAN_EQUALS:
			retVal.setBooleanValue(v1.getDoubleValue() <= v2.getDoubleValue());
			break;

		case GREATER_THAN_EQUALS:
			retVal.setBooleanValue(v1.getDoubleValue() >= v2.getDoubleValue());
			break;

		case EQUALS:
			retVal.setBooleanValue(v1.getObjectValue().equals(v2.getObjectValue()));
			break;

		case NOT_EQUALS:
			retVal.setBooleanValue(!(v1.getObjectValue().equals(v2.getObjectValue())));
			break;

		case LOGICAL_AND:
			retVal.setBooleanValue(v1.getBooleanValue() && v2.getBooleanValue());
			break;

		case LOGICAL_OR:
			retVal.setBooleanValue(v1.getBooleanValue() || v2.getBooleanValue());
			break;

		case LOGICAL_XOR:
			retVal.setBooleanValue(v1.getBooleanValue() != v2.getBooleanValue());
			break;

		default:
			retVal.setDoubleValue(0);
			break;
		}

		valueStack.push(retVal);
		return retVal;

	}

	public void push(Value v) {
		valueStack.push(v);

	}

	public Value pop() {
		return valueStack.pop();
	}

	public void push(BinaryOperation op) {
		opStack.push(op);
	}

	public boolean isEmpty() {
		return valueStack.isEmpty();
	}

	public Value peek() {
		return valueStack.peek();
	}

}
