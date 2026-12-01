/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.functions;

import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.Transformer;
import org.ldram.pce.scene.Actor;

public class ShiftFunction extends AbstractTransformationFunction {

	private ThreeDPoint destination;
	private ThreeDPoint relativeDestinationPoint;
	private ThreeDPoint deltaPointData;

	public ShiftFunction(long startFrame, Actor targetComponent,
			ThreeDPoint destination, long frameSpan,
			boolean isAbsolute) {
		super(startFrame, frameSpan, targetComponent, isAbsolute);
		this.destination = destination;
	}

	@Override
	public void runTransformation(long currentFrame) {
		if (relativeDestinationPoint == null) {
			if (this.isAbsolute()) {
				relativeDestinationPoint = this.getRelativePoint(destination);
			} else {
				relativeDestinationPoint = destination;
			}
		}
		this.runRelativeTranslation(currentFrame);
	}

	private void runRelativeTranslation(long currentFrame) {
		if (deltaPointData == null) {
			deltaPointData = this.getDeltaPoint(relativeDestinationPoint);
		}
		ThreeDPoint dataPoint = new ThreeDPoint(this.getTargetActor().dataAt(currentFrame).getPosition());
		Transformer.applyDelta(dataPoint, deltaPointData);
		this.getTargetActor().setDataAt(currentFrame, new TransformationData(dataPoint, null, null));
	}
}
