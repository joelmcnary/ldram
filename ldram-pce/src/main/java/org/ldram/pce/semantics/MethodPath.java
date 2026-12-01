/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.semantics;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

import org.ldram.common.util.Value;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.scene.Actor;

public class MethodPath {

	private List<String> methodPath;
	private static final Map<Class<?>, Class<?>> wrapperClasses = new java.util.HashMap<Class<?>, Class<?>>();

	static {
		wrapperClasses.put(Double.class, double.class);
		wrapperClasses.put(Long.class, long.class);
		wrapperClasses.put(Short.class, short.class);
		wrapperClasses.put(Byte.class, byte.class);
		wrapperClasses.put(Integer.class, int.class);
		wrapperClasses.put(Character.class, char.class);
		wrapperClasses.put(Float.class, float.class);
	}

	public MethodPath(List<String> methodPath) {
		this.methodPath = methodPath;
	}

	public Value invoke(Object obj, List<Value> argumentList, Context context) throws InterpreterRuntimeException {
		if (methodPath == null || methodPath.isEmpty()) {
			throw new InterpreterRuntimeException("Null-set method path.");
		}
		if (obj == null) {
			throw new InterpreterRuntimeException(
					"Object had no value and was being used in the " + methodPath.get(0) + " method call.");
		}
		if (methodPath.size() > 1) {
			throw new InterpreterRuntimeException("Method Paths are not yet supported.");
		}
		if (obj instanceof Actor) {
			return this.invokeOnActor((Actor) obj, argumentList, context);
		} else {
			return this.invokeOnJavaObject(obj, argumentList);
		}
	}

	private Value invokeOnJavaObject(Object obj, List<Value> argumentList) throws InterpreterRuntimeException {
		Class<?> aClass = obj.getClass();
		Class<?>[] argClasses = this.getArgClasses(argumentList);
		Object[] arguments = this.getArguments(argumentList);
		String methodName = this.methodPath.get(0);
		try {
			List<Method> viableMethods = new ArrayList<Method>();
			for (Method m : aClass.getMethods()) {
				if (m.getName().equals(methodName) && m.getParameterTypes().length == argClasses.length) {
					viableMethods.add(m);
				}
			}
			this.winnowViableMethods(viableMethods, argClasses);
			if (viableMethods.isEmpty()) {
				throw new NoSuchMethodException("Cannot find method " + methodName + "(" + this.getClassNames(argClasses)
						+ ") in class " + aClass.getName());
			}

			Method m = viableMethods.get(0);
			Object retObj = m.invoke(obj, arguments);
			Value retVal = new Value();
			retVal.setValue(retObj);
			return retVal;
		} catch (Exception e) {
			throw new InterpreterRuntimeException(
					"Unable to call " + methodPath.get(0) + " in object of class " + aClass.getName(), e);
		}
	}

	private String getClassNames(Class<?>[] argClasses) {
		StringBuffer buff = new StringBuffer("");
		for (Class<?> aClass : argClasses) {
			if (buff.length() > 0) {
				buff.append(",");
			}
			buff.append(aClass.getName());
		}
		return buff.toString();
	}

	private void winnowViableMethods(List<Method> viableMethods,
			Class<?>[] argClasses) {
		SortedMap<Long, List<Method>> map = new TreeMap<Long, List<Method>>();
		for (Method m : viableMethods) {
			long specificity = getSpecificity(m, argClasses);
			if (specificity >= 0) {
				List<Method> mList = map.get(specificity);
				if (mList == null) {
					mList = new ArrayList<Method>();
					map.put(specificity, mList);
				}
				mList.add(m);
			}
		}
		viableMethods.clear();
		for (List<Method> mList : map.values()) {
			viableMethods.addAll(mList);
		}
	}

	private long getSpecificity(Method m, Class<?>[] argClasses) {
		long specificity = 0L;
		for (int index = 0; index < argClasses.length; index++) {
			Class<?> parameterClass = m.getParameterTypes()[index];
			Class<?> argumentClass = argClasses[index];
			if (this.checkAssignability(parameterClass, argumentClass)) {
				specificity += this.getSpecificity(parameterClass, argumentClass);
			} else {
				// This method is not valid for these classes
				return -1L;
			}
		}
		return specificity;
	}

	// This could be improved for chained interfaces if need be.
	private long getSpecificity(Class<?> parameterClass, Class<?> argumentClass) {
		if (parameterClass.isInterface()) {
			return 1;
		}
		if (parameterClass.equals(argumentClass)) {
			return 0;
		} else if (wrapperClasses.containsKey(argumentClass)) {
			return this.getSpecificity(parameterClass, wrapperClasses.get(argumentClass));
		} else {
			return 1 + getSpecificity(parameterClass, argumentClass.getSuperclass());
		}
	}

	private boolean checkAssignability(Class<?> parameterClass,
			Class<?> argumentClass) {
		if (wrapperClasses.containsKey(argumentClass)) {
			return parameterClass.isAssignableFrom(argumentClass)
					|| parameterClass.equals(wrapperClasses.get(argumentClass));
		} else {
			return parameterClass.isAssignableFrom(argumentClass);
		}
	}

	private Object[] getArguments(List<Value> argumentList) {
		if (argumentList.isEmpty()) {
			return new Object[] {};
		}
		List<Object> array = new ArrayList<Object>();
		for (Value v : argumentList) {
			array.add(v.getObjectValue());
		}

		return array.toArray(new Object[array.size()]);
	}

	private Class<?>[] getArgClasses(List<Value> argumentList) {
		List<Class<?>> array = new ArrayList<Class<?>>();
		for (Value v : argumentList) {
			Class<?> aClass = v.getObjectValue().getClass();
			array.add(aClass);
		}

		return array.toArray(new Class<?>[array.size()]);
	}

	private Value invokeOnActor(Actor namedComponent,
			List<Value> argumentList, Context context) throws InterpreterRuntimeException {

		if (namedComponent.respondsTo(this.methodPath, context)) {
			throw new InterpreterRuntimeException("Not yet supported");
		} else {
			return this.invokeOnJavaObject(namedComponent, argumentList);
		}
	}

}
