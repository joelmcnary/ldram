/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.functions;

import java.util.List;

import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.util.Value;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.handlers.LDRAMFunctionHandler;
import org.ldram.pce.scene.Actor;
import org.ldram.pce.semantics.Context;
import org.ldram.pce.semantics.FormalParameter;
import org.ldram.pce.semantics.IdentifierPath;

public class TransformationFunction
												extends
												AbstractTransformationFunction {

	private IdentifierPath identifierPath;
	private Context context;
	private List<Value> argumentList;

	public TransformationFunction(long startFrame, long frameSpan,
			Actor targetComponent, IdentifierPath identifierPath, List<Value> argumentList, Context context) {
		super(startFrame, frameSpan, targetComponent, false);
		this.identifierPath = identifierPath;
		this.argumentList = argumentList;
		this.context = context;
	}

	@Override
	public void runTransformation(long currentFrame) throws InterpreterRuntimeException {
		StringBuffer functionName = new StringBuffer("");
		for (String pathPart : this.identifierPath) {
			functionName.append(pathPart + ".");
		}
		functionName.deleteCharAt(functionName.length() - 1);
		LDRAMFunctionHandler handler = null;
		if (this.identifierPath.size() == 1) {
			handler = context.getFunction(identifierPath.getIdentifierName(0));
		} else {
			handler = context.getFunction(identifierPath);
		}
		if (handler == null) {
			throw new InterpreterRuntimeException("Could not find function named " + functionName);
		}
		if (handler.getParameterCount() != argumentList.size()) {
			throw new InterpreterRuntimeException(
					"Mismatch argument count processing function "
							+ functionName
							+ ".  Expected "
							+ handler.getParameterCount()
							+ " parameters, have "
							+ argumentList.size() + ".");
		}
		Context functionContext = context.createDerivedContext();

		functionContext.identify("actor", this.getTargetActor());
		functionContext.identify("time", Long.valueOf(currentFrame));
		functionContext.identify("ordinal", Long.valueOf(1 + currentFrame - this.getStartFrame()));
		functionContext.identify("startTime", Long.valueOf(this.getStartFrame()));
		functionContext.identify("endTime", Long.valueOf(this.getStartFrame() + this.getFrameDuration()));
		functionContext.identify("this_function", handler);

		for (int index = 0; index < handler.getParameterCount(); index++) {
			FormalParameter parameter = handler.getParameter(index);
			Value parameterValue = argumentList.get(index);
			functionContext.identify(parameter.getParameterName(), parameterValue);
		}

		Value v = handler.run(functionContext);
		Object transformation = v.getObjectValue();
		if (transformation instanceof TransformationData) {
			this.getTargetActor().setDataAt(currentFrame, (TransformationData) transformation);
		} else if (transformation instanceof TransformationMatrix) {
			this.getTargetActor().setMatrixAt(currentFrame, (TransformationMatrix) transformation);
		} else {
			throw new InterpreterRuntimeException("Function " + functionName + " did not return a t_data or a matrix.");
		}
	}
}
