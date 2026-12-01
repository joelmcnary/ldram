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

public class CameraLookAt extends Actor {

	private Scene parentScene;

	public CameraLookAt(Scene scene) {
		parentScene = scene;
	}

	/*
	 * (non-Javadoc)
	 * @see org.ldram.ldram.process.Actor#dataAt(long)
	 */
	@Override
	public TransformationData dataAt(long frameNumber) {
		CameraCommands commands = parentScene.getCameraCommands(frameNumber);
		ThreeDPoint lookAtPoint = commands.getLookAt();
		if (lookAtPoint == null) {
			lookAtPoint = new ThreeDPoint();
		}
		RotationData rotData = commands.getGlobePosition();
		double cameraRoll = -1 * rotData.getRoll();
		double pitch = -1 * rotData.getPitch();
		double yaw = 180 + rotData.getYaw();

		RotationData rotation = new RotationData(pitch, yaw, cameraRoll).normalize();

		return new TransformationData(lookAtPoint, rotation, new ScaleData());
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
		if (data.getPosition() != null) {
			commands.setLookAt(data.getPosition());
			commands.setGlobular(false);
			if (data.getRotation() == null) {
				commands.setGlobePosition(commands.getGlobeCoordinates(commands.getCameraPosition(), commands.getLookAt()));
			}
		}
		if (data.getRotation() != null) {
			RotationData rotData = data.getRotation();
			double cameraRoll = -1 * rotData.getRoll();
			double pitch = -1 * rotData.getPitch();
			double yaw = 180 + rotData.getYaw();
			commands.setGlobePosition(new RotationData(pitch, yaw, cameraRoll).normalize());

			ThreeDPoint newPoistion = commands.getRelativePoint(commands.getRadius(), commands.getLookAt(),
					commands.getGlobePosition());
			commands.setCameraPosition(newPoistion);
		}
	}

}
