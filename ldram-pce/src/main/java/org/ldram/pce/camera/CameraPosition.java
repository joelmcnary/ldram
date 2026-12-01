/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.camera;

import java.util.List;

import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.scene.Actor;
import org.ldram.pce.scene.Scene;
import org.ldram.pce.semantics.Context;

public class CameraPosition extends Actor {

	private Scene parentScene;

	public CameraPosition(Scene scene) {
		parentScene = scene;
	}

	/*
	 * (non-Javadoc)
	 * @see org.ldram.ldram.process.Actor#dataAt(long)
	 */
	@Override
	public TransformationData dataAt(long frameNumber) {
		CameraCommands commands = parentScene.getCameraCommands(frameNumber);
		ThreeDPoint cameraPoint = commands.getCameraPosition();
		if (cameraPoint == null) {
			cameraPoint = new ThreeDPoint();
		}
		RotationData rotation = new RotationData(commands.getGlobePosition());

		return new TransformationData(cameraPoint, rotation, new ScaleData());
	}

	/*
	 * (non-Javadoc)
	 * @see org.ldram.ldram.process.Actor#identify(java.lang.String,
	 * java.lang.Object)
	 */
	@Override
	public void identify(String identifier, Object objectValue) throws InterpreterRuntimeException {
		throw new InterpreterRuntimeException("Unable to identify attributes for the camera");
	}

	/*
	 * (non-Javadoc)
	 * @see org.ldram.ldram.process.Actor#respondsTo(java.util.List)
	 */
	@Override
	public boolean respondsTo(List<String> methodPath, Context context) {
		return false;
	}

	/*
	 * (non-Javadoc)
	 * @see org.ldram.ldram.process.Actor#setDataAt(long,
	 * org.ldram.common.ldraw.graphics.TransformationData)
	 */
	@Override
	public void setDataAt(long frame, TransformationData data) {
		CameraCommands commands = parentScene.getCameraCommandsForUpdate(frame);
		commands.setGlobular(false);
		if (data.getPosition() != null) {
			commands.setCameraPosition(data.getPosition());
			commands.setGlobeRadius(null);
			if (data.getRotation() == null) {
				commands.setGlobePosition(commands.getGlobeCoordinates(commands.getCameraPosition(), commands.getLookAt()));
			}
		}
		if (data.getRotation() != null) {
			commands.setGlobePosition(new RotationData(data.getRotation()));
			RotationData opposite = this.invertGlobeCoordinates(data.getRotation());
			ThreeDPoint newLookAt = commands.getRelativePoint(commands.getRadius(), commands.getCameraPosition(),
					opposite);
			commands.setLookAt(newLookAt);
		}
	}

	private RotationData invertGlobeCoordinates(RotationData rotation) {
		return new RotationData(rotation.getPitch() * -1, rotation.getYaw() + 180, rotation.getRoll()).normalize();
	}

}
