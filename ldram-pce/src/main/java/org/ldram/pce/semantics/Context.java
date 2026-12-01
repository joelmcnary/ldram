/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.semantics;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import org.ldram.common.util.Value;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.functions.Transformation;
import org.ldram.pce.handlers.LDRAMFunctionHandler;
import org.ldram.pce.handlers.LDRAMMethodHandler;
import org.ldram.pce.scene.Actor;
import org.ldram.pce.scene.Scene;
import org.ldram.pce.util.RangedMap;

public class Context {

	private ProcessingData processingData;
	private OperationHandler opHandler = new OperationHandler();
	private Stack<TimeFunction> timeFunctionStack = new Stack<TimeFunction>();

	private Map<String, Object> heap = new HashMap<String, Object>();
	private Stack<IdentifierPath> identifierPathStack = new Stack<IdentifierPath>();

	private Stack<List<FormalParameter>> formalParameterListStack = new Stack<List<FormalParameter>>();
	private Map<String, LDRAMFunctionHandler> functionMap = new HashMap<String, LDRAMFunctionHandler>();
	private Stack<List<Value>> argumentListStack = new Stack<List<Value>>();
	private Stack<List<String>> methodIdentifierPathStack = new Stack<List<String>>();
	private Map<String, LDRAMClass> classMap = new HashMap<String, LDRAMClass>();
	private Map<String, LDRAMModule> moduleMap = new HashMap<String, LDRAMModule>();
	private long frameOffset;
	private long frameContext;

	public Context(ProcessingData data) {
		this.processingData = data;
	}

	/**
	 * @return the processingData
	 */
	public ProcessingData getProcessingData() {
		return processingData;
	}

	/**
	 * @param processingData the processingData to set
	 */
	public void setProcessingData(ProcessingData processingData) {
		this.processingData = processingData;
	}

	/**
	 * @return the opHandler
	 */
	public OperationHandler getOpHandler() {
		return opHandler;
	}

	/**
	 * @param opHandler the opHandler to set
	 */
	public void setOpHandler(OperationHandler opHandler) {
		this.opHandler = opHandler;
	}

	/**
	 * @return the timeFunctionStack
	 */
	public Stack<TimeFunction> getTimeFunctionStack() {
		return timeFunctionStack;
	}

	/**
	 * @param timeFunctionStack the timeFunctionStack to set
	 */
	public void setTimeFunctionStack(Stack<TimeFunction> timeFunctionStack) {
		this.timeFunctionStack = timeFunctionStack;
	}

	/**
	 * @return the heap
	 */
	public Map<String, ? extends Object> getHeap() {
		return heap;
	}

	/**
	 * @param heap the heap to set
	 */
	public void setHeap(Map<String, Object> heap) {
		this.heap = heap;
	}

	/**
	 * @return the identifierPathStack
	 */
	public Stack<IdentifierPath> getIdentifierPathStack() {
		return identifierPathStack;
	}

	/**
	 * @param identifierPathStack the identifierPathStack to set
	 */
	public void setIdentifierPathStack(Stack<IdentifierPath> identifierPathStack) {
		this.identifierPathStack = identifierPathStack;
	}

	// Pass-through

	// /**
	// * @return
	// * @see org.ldram.pce.semantics.ProcessingData#getBuildDirectory()
	// */
	// public File getBuildDirectory() {
	// return processingData.getBuildDirectory();
	// }
	//
	// /**
	// * @return
	// * @see org.ldram.pce.semantics.ProcessingData#getEndFrame()
	// */
	// public long getEndFrame() {
	// return processingData.getEndFrame();
	// }
	//
	// /**
	// * @return
	// * @see org.ldram.pce.semantics.ProcessingData#getEndRenderFrame()
	// */
	// public Long getEndRenderFrame() {
	// return processingData.getEndRenderFrame();
	// }
	//
	// /**
	// * @return
	// * @see org.ldram.pce.semantics.ProcessingData#getFrameList()
	// */
	// public List<File> getFrameList() {
	// return processingData.getFrameList();
	// }
	//
	/**
	 * @return
	 * @see org.ldram.pce.semantics.ProcessingData#getFramesPerSecond()
	 */
	public double getFramesPerSecond() {
		return processingData.getFramesPerSecond();
	}

	//
	// /**
	// * @return
	// * @see org.ldram.pce.semantics.ProcessingData#getInputFile()
	// */
	// public File getScript() {
	// return processingData.getScript();
	// }
	//
	/**
	 * @return
	 * @see org.ldram.pce.semantics.ProcessingData#getInputParentDirectory()
	 */
	public File getScriptDirectory() {
		return processingData.getScriptDirectory();
	}

	//
	//
	// /**
	// * @return
	// * @see org.ldram.pce.semantics.ProcessingData#getOutputDirectory()
	// */
	// public File getOutputDirectory() {
	// return processingData.getOutputDirectory();
	// }
	//
	// /**
	// * @return
	// * @see org.ldram.pce.semantics.ProcessingData#getOutputFileList()
	// */
	// public List<File> getOutputFileList() {
	// return processingData.getOutputFileList();
	// }
	//
	/**
	 * @return
	 * @see org.ldram.pce.semantics.ProcessingData#getScene()
	 */
	public Scene getScene() {
		return processingData.getScene();
	}

	//
	// /**
	// * @return
	// * @see org.ldram.pce.semantics.ProcessingData#getStartRenderFrame()
	// */
	// public Long getStartRenderFrame() {
	// return processingData.getStartRenderFrame();
	// }
	//
	/**
	 * @return
	 * @see org.ldram.pce.semantics.ProcessingData#getTransformationMap()
	 */
	public RangedMap<Long, Transformation> getTransformationMap() {
		return processingData.getTransformationMap();
	}

	/**
	 * @param endFrame
	 * @see org.ldram.pce.semantics.ProcessingData#setEndFrame(long)
	 */
	public void setEndFrame(long endFrame) {
		processingData.setEndFrame(endFrame);
	}

	public void evaluateIdentifierPath() throws InterpreterRuntimeException {
		identifierPathStack.pop().evaluate(this, this.frameContext);
	}

	public Context createDerivedContext() {
		Context derivedContext = new Context(processingData);
		derivedContext.functionMap = functionMap;
		derivedContext.classMap = classMap;
		return derivedContext;
	}

	public void identify(String name, Object value) {
		if (value instanceof Value) {
			value = ((Value) value).getObjectValue();
		}
		heap.put(name, value);
	}

	public void newFormalParameterList() {
		this.formalParameterListStack.push(new java.util.ArrayList<FormalParameter>());
	}

	public List<FormalParameter> popParameterList() {
		return this.formalParameterListStack.pop();
	}

	public void addFormalParameter(FormalParameter param) {
		this.formalParameterListStack.peek().add(param);
	}

	public void registerFunction(LDRAMFunctionHandler functionHandler) {
		functionMap.put(functionHandler.getFunctionName(), functionHandler);
	}

	public LDRAMFunctionHandler getFunction(String functionName) {
		return functionMap.get(functionName);
	}

	public void pushNewArgumentList() {
		this.argumentListStack.push(new java.util.ArrayList<Value>());
	}

	public List<Value> popArgumentList() {
		return this.argumentListStack.pop();
	}

	public void addArgument(Value argument) {
		this.argumentListStack.peek().add(argument);
	}

	public void pushNewMethodIdentifierPath() {
		this.methodIdentifierPathStack.push(new ArrayList<String>());

	}

	public List<String> popMethodIdentifierPath() {
		return this.methodIdentifierPathStack.pop();
	}

	public void addMethodIdentifier(String methodIdentifier) {
		this.methodIdentifierPathStack.peek().add(methodIdentifier);
	}

	public LDRAMMethodHandler getMethod(Actor nc, List<String> methodIdentifierPath)
			throws InterpreterRuntimeException {
		String className = null;
		String methodName = null;
		if (nc.getIsaList() == null || nc.getIsaList().size() < 1) {
			throw new InterpreterRuntimeException("Attempt to call method on named component without any isa.");
		}
		if (methodIdentifierPath.size() > 1) {
			className = methodIdentifierPath.get(0);
			methodName = methodIdentifierPath.get(1);
			if (!nc.getIsaList().contains(className)) {
				throw new InterpreterRuntimeException("Invalid class (" + className + ") for named component.");
			}
		} else if (nc.getIsaList().size() > 1) {
			methodName = methodIdentifierPath.get(0);
			for (String testClassName : nc.getIsaList()) {
				if (className == null) {
					LDRAMClass testClass = this.getLDRAMClass(testClassName);
					if (testClass.respondsTo(methodName)) {
						className = testClassName;
					}
				}
			}
			if (className == null) {
				throw new InterpreterRuntimeException("Unable to find class that responds to method " + methodName);
			}
		} else {
			methodName = methodIdentifierPath.get(0);
			className = nc.getIsaList().get(0);
		}
		LDRAMClass aClass = this.getLDRAMClass(className);
		if (className == null) {
			throw new InterpreterRuntimeException("Unable to determine class for method call.");
		}
		if (aClass == null) {
			throw new InterpreterRuntimeException("Unknown class named " + className);
		}
		if (!aClass.respondsTo(methodName)) {
			throw new InterpreterRuntimeException("Class " + className + " does not respond to method " + methodName);
		}
		return aClass.getMethod(methodName);

	}

	public LDRAMClass getLDRAMClass(String className) {
		return classMap.get(className);
	}

	public void registerClass(LDRAMClass aClass) {
		classMap.put(aClass.getName(), aClass);
	}

	public LDRAMModule getModule(String moduleName) {
		return moduleMap.get(moduleName);
	}

	public void registerModule(LDRAMModule aModule) {
		moduleMap.put(aModule.getName(), aModule);
	}

	public LDRAMFunctionHandler getFunction(IdentifierPath identifierPath) {
		String moduleName = identifierPath.getIdentifierName(0);
		LDRAMModule module = this.getModule(moduleName);

		return module.getFunction(identifierPath.getIdentifierName(1));
	}

	public long getFrameOffset() {
		return frameOffset;
	}

	public void setFrameOffset(long fo) {
		frameOffset = fo;
	}

	public void setFrameContext(long calculatedFrame) {
		frameContext = calculatedFrame;
	}

	public long getFrameContext() {
		return this.frameContext;
	}

}
