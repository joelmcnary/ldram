/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.functions;

import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.Transformer;
import org.ldram.pce.scene.Actor;

public class TranslateFunction extends AbstractTransformationFunction {

	private TransformationData destination;

	private ThreeDPoint relativeDestinationPoint;
	private ThreeDPoint deltaPointData;

	private RotationData relativeDestinationRotation;
	private RotationData deltaRotationData;

	private ScaleData stepScale;
	private ScaleData destinationScale;

	public TranslateFunction(long startFrame, Actor targetComponent,
			TransformationData destination, long frameSpan,
			boolean isAbsolute) {
		super(startFrame, frameSpan, targetComponent, isAbsolute);
		this.destination = destination;
	}

	@Override
	public void runTransformation(long currentFrame) {
		if (relativeDestinationPoint == null) {
			if (this.isAbsolute()) {
				relativeDestinationPoint = this.getRelativePoint(destination.getPosition());
			} else {
				relativeDestinationPoint = destination.getPosition();
			}
		}
		if (relativeDestinationRotation == null) {
			if (this.isAbsolute()) {
				relativeDestinationRotation = this.getRelativeRotation(destination.getRotation());
			} else {
				relativeDestinationRotation = destination.getRotation();
			}
		}
		if (destinationScale == null) {
			if (this.isAbsolute()) {
				destinationScale = destination.getScale();
			} else {
				destinationScale = this.getDestinationScale(destination.getScale());
			}
		}

		this.runTranslation(currentFrame);
	}

	private void runTranslation(long currentFrame) {
		if (deltaPointData == null) {
			deltaPointData = this.getDeltaPoint(relativeDestinationPoint);
		}
		ThreeDPoint dataPoint = new ThreeDPoint(this.getTargetActor().dataAt(currentFrame).getPosition());
		Transformer.applyDelta(dataPoint, deltaPointData);

		if (deltaRotationData == null) {
			deltaRotationData = this.getDeltaRotation(this.relativeDestinationRotation);
		}
		RotationData rotationData = new RotationData(this.getTargetActor().dataAt(currentFrame).getRotation());
		Transformer.applyDelta(rotationData, deltaRotationData);

		if (stepScale == null) {
			stepScale = this.getStepScale(destinationScale);
		}

		TransformationData currentTransformation = this.getTargetActor().dataAt(currentFrame);
		ScaleData currentScale = currentTransformation.getScale();

		ScaleData newScale = new ScaleData(currentScale.getXScale() + stepScale.getXScale(),
				currentScale.getYScale() + stepScale.getYScale(), currentScale.getZScale() + stepScale.getZScale());

		this.getTargetActor().setDataAt(currentFrame, new TransformationData(dataPoint, rotationData, newScale));
	}
}
