/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.functions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.ldraw.graphics.Transformer;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.scene.Actor;
import org.ldram.pce.scene.SceneUtil;

public class AddFunction extends AbstractTransformationFunction {

	private Actor addend;
	private Actor commonAncestor;
	private List<Actor> commonToThis;
	private List<Actor> addendToCommon;

	public AddFunction(long startFrame, long frameSpan,
			Actor targetComponent, Actor addend) {
		super(startFrame, frameSpan, targetComponent, false);
		this.addend = addend;
		commonAncestor = SceneUtil.findCommonAncestor(this.getTargetActor(), addend, startFrame);
		if (commonAncestor == null) {
			addendToCommon = new ArrayList<Actor>();
			addendToCommon.add(addend);
			commonToThis = SceneUtil.getPath(this.getTargetActor(), startFrame);
		} else {
			addendToCommon = SceneUtil.findPath(commonAncestor, addend, startFrame);
			commonToThis = SceneUtil.findPath(commonAncestor, this.getTargetActor(), startFrame);

		}

	}

	@Override
	public void runTransformation(long currentFrame)
			throws InterpreterRuntimeException {
		TransformationMatrix newMatrix = this.getRelativeMatrix(addend, currentFrame);
		TransformationData data = new TransformationData(newMatrix);
		addend.setDataAt(currentFrame, data);
	}

	private TransformationMatrix getRelativeMatrix(Actor addend,
			long frame) {
		List<TransformationMatrix> addendToCommonMatrices = SceneUtil.getTransformationMatrices(addendToCommon, frame);
		Collections.reverse(addendToCommonMatrices);
		List<TransformationMatrix> commonToThisMatricies = SceneUtil.getTransformationMatrices(commonToThis, frame);
		// Matrix multiplication, while not commutative, is associative.
		TransformationMatrix addendMatrix = Transformer.multiplyMatricies(addendToCommonMatrices);
		TransformationMatrix thisMatrix = Transformer.multiplyMatricies(commonToThisMatricies);

		TransformationMatrix newMatrix = Transformer.transform(addendMatrix, thisMatrix.inverse());
		return newMatrix;
	}

}
