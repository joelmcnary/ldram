/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.semantics;

import java.util.HashMap;
import java.util.Map;

import org.ldram.pce.handlers.LDRAMFunctionHandler;

public class LDRAMModule {

	private Map<String, LDRAMFunctionHandler> functionMap = new HashMap<String, LDRAMFunctionHandler>();
	private String name;

	public boolean respondsTo(String methodName) {
		return functionMap.containsKey(methodName);
	}

	public LDRAMFunctionHandler getFunction(String methodName) {
		return functionMap.get(methodName);
	}

	public void registerFunction(LDRAMFunctionHandler functionHandler) {
		functionMap.put(functionHandler.getFunctionName(), functionHandler);
	}

	/**
	 * @return the className
	 */
	public String getName() {
		return name;
	}

	/**
	 * @param className the className to set
	 */
	public void setName(String className) {
		this.name = className;
	}

}
