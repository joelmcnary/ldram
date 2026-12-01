/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.scene;

import java.util.List;

import org.ldram.common.ldram.file.ActorPlaceHolder;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.TransformationMatrix;

public class RootActor extends Actor {

	/*
	 * (non-Javadoc)
	 * @see org.ldram.ldram.process.scene.Actor#populateComponentToList( java.
	 * util.List, long)
	 */
	@Override
	public void populateComponentToList(List<LDrawFileLine> newFileLineList,
			String name, TransformationMatrix parentContext, long frameNumber) {
		for (LDrawFileLine line : this.getComponentLines(frameNumber)) {
			if (line instanceof ActorPlaceHolder) {
				ActorPlaceHolder placeHolder = (ActorPlaceHolder) line;
				Actor component = CentralCasting
						.getActorForReference(
								placeHolder.getActorId());
				if (component != null) {
					String childName = this.getNameForComponent(component,
							frameNumber);
					component.populateComponentToList(newFileLineList,
							childName, parentContext, frameNumber);
				}
			} else {
				newFileLineList.add(line);
			}
		}
	}

	@Override
	public void initializePositions() {
		TransformationMatrix thisPosition = new TransformationMatrix();
		for (LDrawFileLine fileLine : this.getComponentLines(0L)) {
			if (fileLine instanceof ActorPlaceHolder) {
				ActorPlaceHolder ph = (ActorPlaceHolder) fileLine;
				Actor child = CentralCasting.getActorForReference(ph.getActorId());
				child.initializePositions();
				TransformationData data = child.dataAt(0L);
				TransformationMatrix childM = data.getTransformation();
				child.internalSetData(0L, new TransformationData(childM));
			}
			this.internalSetData(0L, new TransformationData(thisPosition));
		}
	}
}
