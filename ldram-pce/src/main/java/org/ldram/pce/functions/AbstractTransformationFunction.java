/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.functions;

import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.pce.scene.Actor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class AbstractTransformationFunction implements Transformation {
	private long startFrame;
	private long frameSpan;
	private Actor targetActor;
	private boolean absolute;
	private TransformationData originalTransformation;

	public AbstractTransformationFunction(long startFrame, long frameSpan,
			Actor targetActor, boolean isAbsolute) {
		super();
		this.startFrame = startFrame;
		this.frameSpan = frameSpan;
		this.targetActor = targetActor;
		this.absolute = isAbsolute;
	}

	protected boolean isLastFrame(long currentFrame) {
		return currentFrame == startFrame + frameSpan - 1;
	}

	protected ThreeDPoint getRelativePoint(ThreeDPoint destination) {
		if (this.getOriginalTransformation() == null) {
			this.setOriginalTransformation(this.getTargetActor().dataAt(this.getStartFrame()));
		}

		TransformationData data = this.getOriginalTransformation();
		ThreeDPoint currentPosition = data.getPosition();
		double deltaX = destination.getX() - currentPosition.getX();
		double deltaY = destination.getY() - currentPosition.getY();
		double deltaZ = destination.getZ() - currentPosition.getZ();
		return new ThreeDPoint(deltaX, deltaY, deltaZ);
	}

	protected ThreeDPoint getDeltaPoint(ThreeDPoint relativeDestinationPoint) {
		long frameDuration = this.getFrameDuration();

		double stepShiftX = relativeDestinationPoint.getX() / frameDuration;
		double stepShiftY = relativeDestinationPoint.getY() / frameDuration;
		double stepShiftZ = relativeDestinationPoint.getZ() / frameDuration;

		return new ThreeDPoint(stepShiftX, stepShiftY, stepShiftZ);
	}

	protected long getFrameDuration() {
		return this.frameSpan == 0L ? 1L : this.frameSpan;
	}

	protected RotationData getRelativeRotation(RotationData destination) {
		if (this.getOriginalTransformation() == null) {
			this.setOriginalTransformation(this.getTargetActor().dataAt(this.getStartFrame()));
		}

		TransformationData data = this.getOriginalTransformation();
		RotationData currentPosition = data.getRotation();
		double deltaPitch = destination.getPitch() - currentPosition.getPitch();
		double deltaYaw = destination.getYaw() - currentPosition.getYaw();
		double deltaRoll = destination.getRoll() - currentPosition.getRoll();
		return new RotationData(deltaPitch, deltaYaw, deltaRoll);
	}

	protected RotationData getDeltaRotation(RotationData destinationRotation) {
		long frameDuration = this.getFrameDuration();

		double stepShiftPitch = destinationRotation.getPitch() / frameDuration;
		double stepShiftYaw = destinationRotation.getYaw() / frameDuration;
		double stepShiftRoll = destinationRotation.getRoll() / frameDuration;

		return new RotationData(stepShiftPitch, stepShiftYaw, stepShiftRoll);
	}

	protected ScaleData getDestinationScale(ScaleData destination) {
		if (this.getOriginalTransformation() == null) {
			this.setOriginalTransformation(this.getTargetActor().dataAt(this.getStartFrame()));
		}
		TransformationData data = this.getOriginalTransformation();
		ScaleData currentPosition = data.getScale();
		double absoluteXScale = destination.getXScale() * currentPosition.getXScale();
		double absoluteYScale = destination.getYScale() * currentPosition.getYScale();
		double absoluteZScale = destination.getZScale() * currentPosition.getZScale();
		return new ScaleData(absoluteXScale, absoluteYScale, absoluteZScale);
	}

	protected ScaleData getStepScale(ScaleData destinationScale) {
		long frameDuration = this.getFrameDuration();
		if (this.getOriginalTransformation() == null) {
			this.setOriginalTransformation(this.getTargetActor().dataAt(this.getStartFrame()));
		}
		TransformationData originalTransformationData = this.getOriginalTransformation();
		ScaleData originalScale = originalTransformationData.getScale();

		double stepXScale = (destinationScale.getXScale() - originalScale.getXScale()) / frameDuration;
		double stepYScale = (destinationScale.getYScale() - originalScale.getYScale()) / frameDuration;
		double stepZScale = (destinationScale.getZScale() - originalScale.getZScale()) / frameDuration;

		return new ScaleData(stepXScale, stepYScale, stepZScale);
	}

}
