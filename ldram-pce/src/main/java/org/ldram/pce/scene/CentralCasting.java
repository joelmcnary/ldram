/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce.scene;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.ldram.common.ldram.file.ActorLine;

public class CentralCasting {

	private static Map<String, Actor> namedComponentRegistry = new HashMap<>();

	public static String getReferenceForActor(Actor nCom) {
		if (nCom == null) {
			return null;
		}
		String componentId = nCom.getActorId();
		if (componentId == null) {
			componentId = UUID.randomUUID().toString();
			nCom.setActorId(componentId);
		}
		namedComponentRegistry.put(componentId, nCom);
		return componentId;
	}

	public static Actor getActorForReference(String reference) {
		return namedComponentRegistry.get(reference);
	}

	public static ActorLine getLineForActor(Actor namedComponent, String name, long frameNumber) {
		ActorLine line = new ActorLine(null);
		line.setActorName(name);
		line.setRotationPoint(namedComponent.getRotationPoint());
		line.setIsaList(namedComponent.getIsaList());
		line.setMultiLined(namedComponent.getComponentLines(frameNumber).size() > 1);
		line.setRelativeMatrix(namedComponent.dataAt(frameNumber).getTransformation());
		line.setAlpha(namedComponent.visiblityAt(frameNumber));
		return line;
	}
}
