/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.functions;

import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.Transformer;
import org.ldram.pce.scene.Actor;

public class RotateFunction extends AbstractTransformationFunction {

	private RotationData destination;
	private RotationData relativeDestinationRotation;
	private RotationData deltaRotationData;

	public RotateFunction(long startFrame, Actor targetComponent,
			RotationData destination, long frameSpan,
			boolean isAbsolute) {
		super(startFrame, frameSpan, targetComponent, isAbsolute);
		this.destination = destination;
	}

	@Override
	public void runTransformation(long currentFrame) {
		// For rotation around a point other than the origin
		// https://math.stackexchange.com/questions/3715122/rotating-orienting-in-3d-space-around-any-point-and-any-axes
		// X,Y,Z coords of neew matrix = ThreeDPoint(rotPOint) - (RotScaleMatrix *
		// ThreeDPoint(rotPoint))
		if (relativeDestinationRotation == null) {
			if (this.isAbsolute()) {
				relativeDestinationRotation = this.getRelativeRotation(destination);
			} else {
				relativeDestinationRotation = destination;
			}
		}
		this.runRelativeTranslation(currentFrame);
	}

	private void runRelativeTranslation(long currentFrame) {
		if (deltaRotationData == null) {
			deltaRotationData = this.getDeltaRotation(this.relativeDestinationRotation);
		}
		RotationData data = new RotationData(this.getTargetActor().dataAt(currentFrame).getRotation());
		Transformer.applyDelta(data, deltaRotationData);
		this.getTargetActor().setDataAt(currentFrame, new TransformationData(null, data, null));
	}
}
