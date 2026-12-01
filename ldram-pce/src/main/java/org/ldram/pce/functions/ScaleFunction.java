/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.functions;

import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.pce.scene.Actor;

public class ScaleFunction extends AbstractTransformationFunction {

	private ScaleData destination;
	private ScaleData stepScale;
	private ScaleData destinationScale;

	public ScaleFunction(long startFrame, Actor targetComponent,
			ScaleData destination, long frameSpan,
			boolean isAbsolute) {
		super(startFrame, frameSpan, targetComponent, isAbsolute);
		this.destination = destination;
	}

	@Override
	public void runTransformation(long currentFrame) {
		if (destinationScale == null) {
			if (this.isAbsolute()) {
				destinationScale = destination;
			} else {
				destinationScale = this.getDestinationScale(destination);
			}
		}
		this.runAbsoluteTranslation(currentFrame);
	}

	// Scale is multiplicative, so to get a linear function we calculate the
	// destination
	// first and then scale linearly to it. Note that this is the opposite of
	// Rotate and Translate
	// which works primarily with the relative data.
	private void runAbsoluteTranslation(long currentFrame) {
		if (stepScale == null) {
			stepScale = this.getStepScale(destinationScale);
		}

		TransformationData currentTransformation = this.getTargetActor().dataAt(currentFrame);
		ScaleData currentScale = currentTransformation.getScale();

		ScaleData newScale = new ScaleData(currentScale.getXScale() + stepScale.getXScale(),
				currentScale.getYScale() + stepScale.getYScale(), currentScale.getZScale() + stepScale.getZScale());

		this.getTargetActor().setDataAt(currentFrame, new TransformationData(null, null, newScale));
	}
}
