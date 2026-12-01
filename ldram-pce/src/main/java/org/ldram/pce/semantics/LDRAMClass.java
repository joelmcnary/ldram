/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.semantics;

import java.util.HashMap;
import java.util.Map;

import org.ldram.pce.handlers.LDRAMMethodHandler;
import org.ldram.pce.scene.Actor;

public class LDRAMClass extends LDRAMModule {

	private Map<String, LDRAMMethodHandler> methodMap = new HashMap<String, LDRAMMethodHandler>();
	private Map<String, ClassMemberDefinition> members = new HashMap<String, ClassMemberDefinition>();

	public boolean respondsTo(String methodName) {
		return super.respondsTo(methodName) || methodMap.containsKey(methodName);
	}

	public void registerMember(ClassMemberDefinition def) {
		members.put(def.getName(), def);
	}

	public void registerMethod(LDRAMMethodHandler def) {
		methodMap.put(def.getMethodName(), def);
	}

	public LDRAMMethodHandler getMethod(String methodName) {
		return methodMap.get(methodName);
	}

	public Context getContextFor(Actor nc, Context context, long frameNumber) {
		context = context.createDerivedContext();
		for (String member : members.keySet()) {
			context.identify(member, nc.dereference(member, frameNumber));
		}
		context.identify("self", nc);
		return context;
	}
}
