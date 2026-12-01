/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.semantics;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.ldram.common.util.Value;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.scene.Actor;

public class IdentifierPath implements Iterable<String> {

	private List<String> identifierNameList = new ArrayList<String>();

	public int size() {
		return identifierNameList.size();
	}

	public void addIdentifier(String identifierName) {
		identifierNameList.add(identifierName);
	}

	public String getIdentifierName(int index) {
		return identifierNameList.get(index);
	}

	public void assignValue(Context context, Value value, long frameNumber) throws InterpreterRuntimeException {
		if (this.identifierNameList.isEmpty()) {
			throw new InterpreterRuntimeException("Unable to evaluate an empty identifier path.");
		}

		if (identifierNameList.size() == 1) {
			context.identify(identifierNameList.get(0), value.getObjectValue());
		} else {
			String identifierName = this.getIdentifierName(0);
			Object obj;
			if (context.getHeap().containsKey(identifierName)) {
				obj = context.getHeap().get(identifierName);
			} else {
				obj = context.getScene().getActor(identifierName, frameNumber);
			}
			obj = this.dereference(obj, 1, this.identifierNameList.size() - 1, frameNumber);
			String identifier = this.identifierNameList.get(this.identifierNameList.size() - 1);
			if (obj instanceof Actor) {
				((Actor) obj).identify(identifier, value.getObjectValue());
			} else {
				this.javaAssignValue(obj, identifier, value.getObjectValue());
			}
		}

		context.getOpHandler().push(value);
	}

	private void javaAssignValue(Object obj, String identifierName,
			Object objectValue) throws InterpreterRuntimeException {
		Class<? extends Object> aClass = obj.getClass();
		try {
			Field f = aClass.getField(identifierName);
			f.set(obj, objectValue);
		} catch (Exception e) {
			throw new InterpreterRuntimeException(
					"Unable to dereference field " + identifierName + " in object of class " + aClass.getName(), e);
		}
	}

	public void evaluate(Context context, long frameNumber) throws InterpreterRuntimeException {
		if (this.identifierNameList.isEmpty()) {
			throw new InterpreterRuntimeException("Unable to evaluate an empty identifier path.");
		}
		String identifierName = this.getIdentifierName(0);
		Object obj;
		if (context.getHeap().containsKey(identifierName)) {
			obj = context.getHeap().get(identifierName);
		} else {
			obj = context.getScene().getActor(identifierName, frameNumber);
		}

		obj = this.dereference(obj, 1, this.identifierNameList.size(), frameNumber);
		Value v = new Value();
		v.setValue(obj);
		context.getOpHandler().push(v);

	}

	private Object dereference(Object obj, int index, int stopIndex, long frameNumber)
			throws InterpreterRuntimeException {
		// Stop recursion
		if (index >= stopIndex) {
			return obj;
		}
		String identifierName = this.getIdentifierName(index);
		Object dereferenced;
		if (obj == null) {
			throw new InterpreterRuntimeException(
					"Object named " + identifierName + " had no value at frame " + frameNumber
							+ " and was being dereferenced.");
		}
		if (obj instanceof Actor) {
			dereferenced = this.dereference((Actor) obj, index, frameNumber);
		} else {
			Class<? extends Object> aClass = obj.getClass();
			try {
				Field f = aClass.getField(identifierName);
				dereferenced = f.get(obj);
			} catch (Exception e) {
				throw new InterpreterRuntimeException(
						"Unable to dereference field " + identifierName + " in object of class " + aClass.getName(), e);
			}
		}

		return this.dereference(dereferenced, index + 1, stopIndex, frameNumber);
	}

	private Object dereference(Actor obj, int index, long frameNumber) {
		String identifierName = this.getIdentifierName(index);
		return obj.dereference(identifierName, frameNumber);

	}

	@Override
	public Iterator<String> iterator() {
		return identifierNameList.iterator();
	}

}
