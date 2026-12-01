/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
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
import org.ldram.grammar.LDRAMAddExpr;
import org.ldram.grammar.LDRAMAddStatement;
import org.ldram.grammar.LDRAMArgument;
import org.ldram.grammar.LDRAMArgumentList;
import org.ldram.grammar.LDRAMColorStatement;
import org.ldram.grammar.LDRAMHideStatement;
import org.ldram.grammar.LDRAMIdentifier;
import org.ldram.grammar.LDRAMMethodStatementList;
import org.ldram.grammar.LDRAMNumConst;
import org.ldram.grammar.LDRAMObjectCallStatement;
import org.ldram.grammar.LDRAMPoint;
import org.ldram.grammar.LDRAMPointConst;
import org.ldram.grammar.LDRAMRemoveStatement;
import org.ldram.grammar.LDRAMRotateStatement;
import org.ldram.grammar.LDRAMRotation;
import org.ldram.grammar.LDRAMRotationConst;
import org.ldram.grammar.LDRAMScale;
import org.ldram.grammar.LDRAMScaleConst;
import org.ldram.grammar.LDRAMScaleStatement;
import org.ldram.grammar.LDRAMShiftStatement;
import org.ldram.grammar.LDRAMShowStatement;
import org.ldram.grammar.LDRAMTimeExpr;
import org.ldram.grammar.LDRAMTransformStatement;
import org.ldram.grammar.LDRAMTranslateStatement;
import org.ldram.grammar.Node;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.functions.AddFunction;
import org.ldram.pce.functions.RotateFunction;
import org.ldram.pce.functions.ScaleFunction;
import org.ldram.pce.functions.ShiftFunction;
import org.ldram.pce.functions.TransformationFunction;
import org.ldram.pce.functions.TranslateFunction;
import org.ldram.pce.scene.Actor;
import org.ldram.pce.semantics.Context;
import org.ldram.pce.semantics.FormalParameter;
import org.ldram.pce.semantics.IdentifierPath;

public class LDRAMMethodHandler {

	private Context context;
	private LDRAMExpressionHandler expressionHandler;
	private static final Map<Class<?>, Method> methodMap;
	private LDRAMMethodStatementList methodStatementList;
	private String methodName;
	private List<FormalParameter> paramList;

	static {
		methodMap = new java.util.HashMap<Class<?>, Method>();
		Class<LDRAMMethodHandler> aClass = LDRAMMethodHandler.class;
		for (Method method : aClass.getMethods()) {
			if ("handleNode".equals(method.getName()) && method.getParameterTypes().length == 1) {
				Class<?> parameterType = method.getParameterTypes()[0];
				methodMap.put(parameterType, method);
			}
		}
	}

	public LDRAMMethodHandler(String methodName,
			List<FormalParameter> paramList,
			LDRAMMethodStatementList methodStatementList) {

		this.methodName = methodName;
		this.paramList = paramList;
		this.methodStatementList = methodStatementList;
	}

	public int getParameterCount() {
		return paramList.size();
	}

	public FormalParameter getParameter(int index) {
		return paramList.get(index);
	}

	/**
	 * @return the methodName
	 */
	public String getMethodName() {
		return methodName;
	}

	/**
	 * @param methodName the methodName to set
	 */
	public void setMethodName(String methodName) {
		this.methodName = methodName;
	}

	public LDRAMMethodHandler(Context context) {
		super();
		this.context = context;
		expressionHandler = new LDRAMExpressionHandler(context);
	}

	public LDRAMMethodHandler(LDRAMMethodStatementList methodStatementList) {
		super();
		this.methodStatementList = methodStatementList;
	}

	public void run(Context context) throws InterpreterRuntimeException {
		this.context = context;
		expressionHandler = new LDRAMExpressionHandler(context);
		this.dispatchNode(methodStatementList);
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

	public void handleNode(LDRAMArgumentList node) throws InterpreterRuntimeException {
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

	private long popFrame() {
		long calculatedFrame = context.getOpHandler().pop().getLongValue();
		calculatedFrame += context.getFrameOffset();
		context.setFrameContext(calculatedFrame);
		return calculatedFrame;
	}

	public void handleNode(LDRAMShiftStatement node) throws InterpreterRuntimeException {
		long frame = this.popFrame();

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		context.evaluateIdentifierPath();
		Actor nc;
		try {
			nc = (Actor) context.getOpHandler().pop().getObjectValue();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Actor required.", cce);
		}

		this.dispatchNode(node.jjtGetChild(1));
		ThreeDPoint destination = (ThreeDPoint) context.getOpHandler().pop().getObjectValue();

		this.dispatchNode(node.jjtGetChild(2));
		long frameDuration = context.getOpHandler().pop().getLongValue();

		Node n = node.jjtGetChild(3);
		boolean absolute = n.jjtGetNumChildren() > 0;
		ShiftFunction function = new ShiftFunction(frame, nc, destination, frameDuration, absolute);
		context.getTransformationMap().put(frame, frame + frameDuration, function);
	}

	public void handleNode(LDRAMTranslateStatement node) throws InterpreterRuntimeException {
		long frame = this.popFrame();

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		context.evaluateIdentifierPath();
		Actor nc;
		try {
			nc = (Actor) context.getOpHandler().pop().getObjectValue();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Actor required.", cce);
		}

		this.expressionHandler.dispatchNode(node.jjtGetChild(1));
		Object data = context.getOpHandler().pop().getObjectValue();
		TransformationData destination;
		if (data instanceof TransformationData) {
			destination = (TransformationData) data;
		} else if (data instanceof TransformationMatrix) {
			destination = new TransformationData((TransformationMatrix) data);
		} else {
			throw new InterpreterRuntimeException("Must specify TransformationData or TransformationMatrix");
		}

		this.dispatchNode(node.jjtGetChild(2));
		long frameDuration = context.getOpHandler().pop().getLongValue();

		Node n = node.jjtGetChild(3);
		boolean absolute = n.jjtGetNumChildren() > 0;
		TranslateFunction function = new TranslateFunction(frame, nc, destination, frameDuration, absolute);
		context.getTransformationMap().put(frame, frame + frameDuration, function);
	}

	public void handleNode(LDRAMRotateStatement node) throws InterpreterRuntimeException {
		long frame = this.popFrame();

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		context.evaluateIdentifierPath();
		Actor nc;
		try {
			nc = (Actor) context.getOpHandler().pop().getObjectValue();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Actor required.", cce);
		}

		this.dispatchNode(node.jjtGetChild(1));
		RotationData destination = (RotationData) context.getOpHandler().pop().getObjectValue();

		this.dispatchNode(node.jjtGetChild(2));
		long frameDuration = context.getOpHandler().pop().getLongValue();

		Node n = node.jjtGetChild(3);
		boolean absolute = n.jjtGetNumChildren() > 0;
		RotateFunction function = new RotateFunction(frame, nc, destination, frameDuration, absolute);
		context.getTransformationMap().put(frame, frame + frameDuration, function);
	}

	public void handleNode(LDRAMScaleStatement node) throws InterpreterRuntimeException {
		long frame = this.popFrame();

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		context.evaluateIdentifierPath();
		Actor nc;
		try {
			nc = (Actor) context.getOpHandler().pop().getObjectValue();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Actor required.", cce);
		}

		this.dispatchNode(node.jjtGetChild(1));
		ScaleData destination = (ScaleData) context.getOpHandler().pop().getObjectValue();

		this.dispatchNode(node.jjtGetChild(2));
		long frameDuration = context.getOpHandler().pop().getLongValue();

		Node n = node.jjtGetChild(3);
		boolean absolute = n.jjtGetNumChildren() > 0;
		ScaleFunction function = new ScaleFunction(frame, nc, destination, frameDuration, absolute);
		context.getTransformationMap().put(frame, frame + frameDuration, function);
	}

	public void handleNode(LDRAMTransformStatement node) throws InterpreterRuntimeException {
		long frame = this.popFrame();

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		context.evaluateIdentifierPath();
		Actor nc;
		try {
			nc = (Actor) context.getOpHandler().pop().getObjectValue();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Actor required.", cce);
		}

		context.getIdentifierPathStack().push(new IdentifierPath());
		context.pushNewArgumentList();
		this.dispatchNode(node.jjtGetChild(1));
		List<Value> argumentList = context.popArgumentList();
		IdentifierPath path = context.getIdentifierPathStack().pop();

		this.dispatchNode(node.jjtGetChild(2));
		long frameDuration = context.getOpHandler().pop().getLongValue();

		TransformationFunction function = new TransformationFunction(frame, frameDuration,
				nc, path, argumentList, context);
		context.getTransformationMap().put(frame, frame + frameDuration, function);
	}

	public void handleNode(LDRAMObjectCallStatement node) throws InterpreterRuntimeException {
		long frame = this.popFrame();

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		context.evaluateIdentifierPath();
		Actor nc;
		try {
			nc = (Actor) context.getOpHandler().pop().getObjectValue();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Actor required.", cce);
		}
		context.pushNewMethodIdentifierPath();
		this.expressionHandler.dispatchNode(node.jjtGetChild(1));
		List<String> methodIdentifierPath = context.popMethodIdentifierPath();

		context.pushNewArgumentList();
		this.dispatchNode(node.jjtGetChild(2));
		List<Value> argumentList = context.popArgumentList();

		Context methodContext = context.createDerivedContext();
		methodContext.setFrameOffset(frame);
		methodContext.identify("this", nc);
		methodContext.identify("self", nc);
		if (nc == null) {
			throw new InterpreterRuntimeException("Null Named Component refrence");
		}

		LDRAMMethodHandler handler = context.getMethod(nc, methodIdentifierPath);
		for (int index = 0; index < handler.getParameterCount(); index++) {
			FormalParameter parameter = handler.getParameter(index);
			Value parameterValue = argumentList.get(index);
			methodContext.identify(parameter.getParameterName(), parameterValue);
		}

		handler.run(methodContext);
	}

	/**
	 * @return the paramList
	 */
	public List<FormalParameter> getParamList() {
		return paramList;
	}

	/**
	 * @param paramList the paramList to set
	 */
	public void setParamList(List<FormalParameter> paramList) {
		this.paramList = paramList;
	}

	public void handleNode(LDRAMShowStatement node) throws InterpreterRuntimeException {
		long frame = this.popFrame();

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		context.evaluateIdentifierPath();
		Actor nc;
		try {
			nc = (Actor) context.getOpHandler().pop().getObjectValue();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Actor required.", cce);
		}

		this.dispatchNode(node.jjtGetChild(1));
		long frameDuration = context.getOpHandler().pop().getLongValue();

		nc.chopVisibilityAfter(frame);
		if (frameDuration == 0) {
			nc.setVisibleAt(frame, true);
		} else {
			int currentAlpha = nc.visiblityAt(frame);
			int destinationAlpha = 255;
			this.setVisibilities(nc, currentAlpha, destinationAlpha, frame, frameDuration);
		}
	}

	public void handleNode(LDRAMHideStatement node) throws InterpreterRuntimeException {
		long frame = this.popFrame();

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		context.evaluateIdentifierPath();
		Actor nc;
		try {
			nc = (Actor) context.getOpHandler().pop().getObjectValue();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Actor required.", cce);
		}

		this.dispatchNode(node.jjtGetChild(1));
		long frameDuration = context.getOpHandler().pop().getLongValue();

		nc.chopVisibilityAfter(frame);
		if (frameDuration == 0) {
			nc.setVisibleAt(frame, false);
		} else {
			int currentAlpha = nc.visiblityAt(frame);
			int destinationAlpha = 0;
			this.setVisibilities(nc, currentAlpha, destinationAlpha, frame, frameDuration);
		}

	}

	private void setVisibilities(Actor nc, int startAlpha,
			int destinationAlpha, long startFrame, long numFrames) {
		double totalAlphaChange = ((double) destinationAlpha) - ((double) startAlpha);
		double alphaDelta = totalAlphaChange / (double) numFrames;
		for (long index = 0; index < numFrames; index++) {
			long frameNumber = startFrame + index;
			double alphaChangeToPoint = ((double) index + 1.0) * alphaDelta;
			int alphaAtFrame = (int) (startAlpha + alphaChangeToPoint);
			nc.setVisibilityAt(frameNumber, alphaAtFrame);
		}
	}

	public void handleNode(LDRAMColorStatement node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();

		for (int index = 0; index < count; index++) {
			this.dispatchNode(node.jjtGetChild(index));
		}
	}

	public void handleNode(LDRAMAddStatement node) throws InterpreterRuntimeException {
		long frame = this.popFrame();

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(0));
		context.evaluateIdentifierPath();
		Actor target;
		try {
			target = (Actor) context.getOpHandler().pop().getObjectValue();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Actor required for target.", cce);
		}

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(1));
		context.evaluateIdentifierPath();
		Actor addend;
		try {
			addend = (Actor) context.getOpHandler().pop().getObjectValue();
		} catch (ClassCastException cce) {
			throw new InterpreterRuntimeException("Actor required for addend.", cce);
		}

		context.getIdentifierPathStack().push(new IdentifierPath());
		this.dispatchNode(node.jjtGetChild(2));
		IdentifierPath identifierPath = context.getIdentifierPathStack().pop();
		String identifierName = identifierPath.getIdentifierName(0);

		AddFunction function = new AddFunction(frame, 1, target, addend);
		context.getTransformationMap().put(frame, frame + 1, function);

		target.addSubComponentWithName(addend, identifierName, frame);
	}

	public void handleNode(LDRAMRemoveStatement node) throws InterpreterRuntimeException {
		int count = node.jjtGetNumChildren();

		for (int index = 0; index < count; index++) {
			this.dispatchNode(node.jjtGetChild(index));
		}
	}

}
