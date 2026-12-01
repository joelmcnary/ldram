/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.scene;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

import org.ldram.common.ldram.file.ActorPlaceHolder;
import org.ldram.common.ldram.file.ObjectEndLine;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.ldraw.graphics.Transformer;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.semantics.Context;

import lombok.Getter;
import lombok.Setter;

public class Actor {

	private SortedMap<Long, VisibilityData> frameToVisibilityMap = new TreeMap<Long, VisibilityData>();

	private SortedMap<Long, TransformationData> frameToPositionMap = new TreeMap<Long, TransformationData>();

	private SortedMap<Long, List<LDrawFileLine>> componentLines = new TreeMap<Long, List<LDrawFileLine>>();

	private SortedMap<Long, Map<String, Actor>> subComponents = new TreeMap<Long, Map<String, Actor>>();

	private SortedMap<Long, Actor> parentComponents = new TreeMap<Long, Actor>();

	private SortedMap<Long, FileActor> parentFiles = new TreeMap<Long, FileActor>();

	private Map<String, Object> members = new HashMap<String, Object>();

	private boolean isMultiLined;

	private ThreeDPoint rotationPoint;

	private java.util.List<String> isaList = new java.util.ArrayList<String>();

	@Getter
	@Setter
	private String actorName;

	@Getter
	@Setter
	private String actorId;

	public Actor() {
		super();
		this.setVisibleAt(0L, true);
		this.componentLines.put(0L, new ArrayList<LDrawFileLine>());
		this.subComponents.put(0L, new HashMap<String, Actor>());
	}

	/**
	 * @return the subComponents
	 */
	public Map<String, Actor> getSubComponents(long frameNumber) {
		if (subComponents.isEmpty()) {
			this.subComponents.put(0L, new HashMap<String, Actor>());
		}
		Map<String, Actor> componentMap = subComponents.get(frameNumber);
		if (componentMap == null) {
			SortedMap<Long, Map<String, Actor>> headMap = this.subComponents.headMap(frameNumber);
			componentMap = headMap.get(headMap.lastKey());
		}

		return componentMap;
	}

	public void addSubComponent(Actor subComponent, String name, long frameNumber) {
		Map<String, Actor> componentMap = this.getSubComponentsForModification(frameNumber);
		componentMap.put(name, subComponent);
		subComponent.addParent(this, frameNumber);
		subComponent.removeFromParentFile(frameNumber);
	}

	private Map<String, Actor> getSubComponentsForModification(long frameNumber) {
		if (subComponents.isEmpty()) {
			this.subComponents.put(0L, new HashMap<String, Actor>());
		}
		Map<String, Actor> componentMap = subComponents.get(frameNumber);
		if (componentMap != null) {
			return componentMap;
		} else {
			Map<String, Actor> componentsToCopy = this.getSubComponents(frameNumber);
			componentMap = new HashMap<String, Actor>(componentsToCopy);
			subComponents.put(frameNumber, componentMap);
		}

		return componentMap;
	}

	/**
	 * @return the parents
	 */
	public Actor getParent(long frameNumber) {
		Actor parent = parentComponents.get(frameNumber);
		if (parent == null) {
			SortedMap<Long, Actor> headMap = this.parentComponents.headMap(frameNumber);
			if (!headMap.isEmpty()) {
				parent = headMap.get(headMap.lastKey());
			}
		}

		return parent;
	}

	public void addParent(Actor parent, long frameNumber) {
		parentComponents.put(frameNumber, parent);
	}

	/**
	 * @return the parents
	 */
	public FileActor getParentFile(long frameNumber) {
		FileActor parent = parentFiles.get(frameNumber);
		if (parent == null) {
			SortedMap<Long, FileActor> headMap = this.parentFiles.headMap(frameNumber);
			if (!headMap.isEmpty()) {
				parent = headMap.get(headMap.lastKey());
			}
		}

		return parent;
	}

	public void addToParentFile(FileActor parent, long frameNumber) {
		parentFiles.put(frameNumber, parent);
	}

	public void removeFromParentFile(long frameNumber) {
		FileActor parentFile = this.getParentFile(frameNumber);
		if (parentFile != null) {
			parentFile.removeComponent(this, frameNumber);
		}
		parentFiles.put(frameNumber, null);
	}

	/**
	 * @return the componentLines
	 */
	public List<LDrawFileLine> getComponentLines(long frame) {
		return this.componentLinesAt(frame);
	}

	private List<LDrawFileLine> getComponentLinesForModification(long frameNumber) {
		if (componentLines.isEmpty()) {
			this.componentLines.put(0L, new ArrayList<LDrawFileLine>());
		}
		List<LDrawFileLine> lines = componentLines.get(frameNumber);
		if (lines != null) {
			return lines;
		} else {
			lines = new ArrayList<LDrawFileLine>();
			List<LDrawFileLine> linesToCopy = this.componentLinesAt(frameNumber);
			for (LDrawFileLine line : linesToCopy) {
				if (line instanceof ActorPlaceHolder) {
					ActorPlaceHolder ncph = (ActorPlaceHolder) line;
					line = ncph.createCopy();
				}
				lines.add(line);
			}
			componentLines.put(frameNumber, lines);
		}

		return lines;

	}

	private List<LDrawFileLine> componentLinesAt(long frameNumber) {
		if (componentLines.isEmpty()) {
			this.componentLines.put(0L, new ArrayList<LDrawFileLine>());
		}
		List<LDrawFileLine> lines = componentLines.get(frameNumber);
		if (lines == null) {
			SortedMap<Long, List<LDrawFileLine>> headMap = this.componentLines.headMap(frameNumber);
			lines = headMap.get(headMap.lastKey());
		}

		return lines;
	}

	/**
	 * @param componentLines the componentLines to set
	 */
	public void addComponentLine(LDrawFileLine componentLine, long frameNumber) {
		this.getComponentLinesForModification(frameNumber).add(componentLine);
	}

	public void populateComponentToList(List<LDrawFileLine> newFileLineList, String name,
			TransformationMatrix parentContext, long frameNumber) {
		if (componentLines.isEmpty() || !this.visibleAt(frameNumber)) {
			return;
		}
		TransformationMatrix m = this.getMatrixAt(frameNumber);
		TransformationMatrix resolvedContext = Transformer.transform(m, parentContext);

		boolean objectReference = componentLines.size() > 1;
		newFileLineList.add(CentralCasting.getLineForActor(this, name, frameNumber));
		for (LDrawFileLine line : this.getComponentLines(frameNumber)) {
			if (line instanceof ActorPlaceHolder) {
				ActorPlaceHolder placeHolder = (ActorPlaceHolder) line;
				Actor component = CentralCasting
						.getActorForReference(placeHolder.getActorId());
				if (component != null) {
					String childName = this.getNameForComponent(component, frameNumber);
					component.populateComponentToList(newFileLineList, childName, resolvedContext, frameNumber);
				}
			} else {
				newFileLineList.add(this.adjustLine(line, resolvedContext));
			}
		}
		if (objectReference) {
			newFileLineList.add(new ObjectEndLine());
		}
	}

	private LDrawFileLine adjustLine(LDrawFileLine line, TransformationMatrix m) {
		line = (LDrawFileLine) line.createCopy();
		Transformer.transform(line, m);
		return line;
	}

	public boolean visibleAt(long frameNumber) {
		if (frameToVisibilityMap.isEmpty()) {
			this.setVisibleAt(0, true);
		}
		VisibilityData visible = frameToVisibilityMap.get(frameNumber);
		if (visible == null) {
			SortedMap<Long, VisibilityData> headMap = this.frameToVisibilityMap.headMap(frameNumber);
			visible = headMap.get(headMap.lastKey());
		}
		return visible.isVisible();
	}

	public void chopVisibilityAfter(long frameNumber) {
		Map<Long, VisibilityData> data = new HashMap<>(this.frameToVisibilityMap.tailMap(frameNumber));
		data.forEach((Long key, VisibilityData value) -> {
			this.frameToVisibilityMap.remove(key);
		});
	}

	public int visiblityAt(long frameNumber) {
		if (frameToVisibilityMap.isEmpty()) {
			this.setVisibleAt(0, true);
		}
		VisibilityData visible = frameToVisibilityMap.get(frameNumber);
		if (visible == null) {
			SortedMap<Long, VisibilityData> headMap = this.frameToVisibilityMap.headMap(frameNumber);
			visible = headMap.get(headMap.lastKey());
		}
		return visible.getAlpha();
	}

	public TransformationData dataAt(long frameNumber) {
		if (frameToPositionMap.isEmpty()) {
			this.initializePositions();
		}

		TransformationData data = frameToPositionMap.get(frameNumber);
		if (data == null) {
			SortedMap<Long, TransformationData> headMap = this.frameToPositionMap.headMap(frameNumber);
			data = headMap.get(headMap.lastKey());
		}

		return data;
	}

	public TransformationMatrix getMatrixAt(long frameNumber) {
		TransformationData data = this.dataAt(frameNumber);
		return data.getTransformation();
	}

	public void setMatrixAt(long frame, TransformationMatrix matrix) {
		this.setDataAt(frame, new TransformationData(matrix));
	}

	public void internalSetData(long frame, TransformationData data) {
		frameToPositionMap.put(frame, data);

	}

	public void setDataAt(long frame, TransformationData data) {
		TransformationData pastData = this.dataAt(frame);
		if (data.getPosition() == null) {
			data.setPosition(new ThreeDPoint(pastData.getPosition()));
		}
		if (data.getRotation() == null) {
			data.setRotation(new RotationData(pastData.getRotation()));
		}
		if (data.getScale() == null) {
			data.setScale(new ScaleData(pastData.getScale()));
		}
		this.internalSetData(frame, data);

	}

	public Object dereference(String identifierName, long frameNumber) {
		if (members.containsKey(identifierName)) {
			return members.get(identifierName);
		}
		return this.getSubComponents(frameNumber).get(identifierName);
	}

	public void identify(String identifier, Object objectValue) throws InterpreterRuntimeException {
		this.members.put(identifier, objectValue);
	}

	public boolean respondsTo(List<String> methodPath, Context context) {
		if (methodPath.isEmpty()) {
			return false;
		}
		String methodName = methodPath.get(0);
		if (methodPath.size() > 1) {
			String className = methodPath.get(0);
			methodName = methodPath.get(1);
			if (!this.getIsaList().contains(className)) {
				return false;
			} else {
				return context.getLDRAMClass(className).respondsTo(methodName);
			}
		}
		for (String aClassName : this.getIsaList()) {
			if (context.getLDRAMClass(aClassName).respondsTo(methodName)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * @return the isMultiLined
	 */
	public boolean isMultiLined() {
		return isMultiLined;
	}

	/**
	 * @param isMultiLined the isMultiLined to set
	 */
	public void setMultiLined(boolean isMultiLined) {
		this.isMultiLined = isMultiLined;
	}

	/**
	 * @return the rotationPoint
	 */
	public ThreeDPoint getRotationPoint() {
		return rotationPoint;
	}

	/**
	 * @param rotationPoint the rotationPoint to set
	 */
	public void setRotationPoint(ThreeDPoint rotationPoint) {
		this.rotationPoint = rotationPoint;
	}

	/**
	 * @return the isaList
	 */
	public java.util.List<String> getIsaList() {
		return isaList;
	}

	/**
	 * @param isaList the isaList to set
	 */
	public void setIsaList(java.util.List<String> isaList) {
		this.isaList = isaList;
	}

	public void setComponentLines(List<LDrawFileLine> newComponentList, long frameNumber) {
		if (newComponentList == null) {
			throw new IllegalArgumentException("Cannot set a null component list");
		}
		componentLines.put(frameNumber, newComponentList);
	}

	protected Actor createCopy() {
		Actor componentCopy = new Actor();
		componentCopy.setIsaList(new ArrayList<String>(this.getIsaList()));
		componentCopy.setMultiLined(this.isMultiLined());
		// componentCopy.setName(this.getName());
		componentCopy.frameToVisibilityMap.putAll(this.frameToVisibilityMap);
		componentCopy.frameToPositionMap.putAll(this.frameToPositionMap);
		if (this.getRotationPoint() != null) {
			componentCopy.setRotationPoint((ThreeDPoint) this.getRotationPoint().createCopy());
		}
		for (Map.Entry<Long, List<LDrawFileLine>> entry : this.componentLines.entrySet()) {
			long frameNumber = entry.getKey();
			List<LDrawFileLine> newList = new ArrayList<LDrawFileLine>();

			for (LDrawFileLine subLine : entry.getValue()) {
				subLine = (LDrawFileLine) subLine.createCopy();
				newList.add(subLine);
				if (subLine instanceof ActorPlaceHolder) {
					ActorPlaceHolder ncp = (ActorPlaceHolder) subLine;
					Actor nc = CentralCasting.getActorForReference(ncp.getActorId());
					String name = this.getNameForComponent(nc, frameNumber);
					componentCopy.addSubComponent(nc, name, frameNumber);
				}
			}
			componentCopy.componentLines.put(entry.getKey(), newList);
		}
		for (Map.Entry<Long, Map<String, Actor>> entry : this.subComponents.entrySet()) {
			long frameNumber = entry.getKey();
			Map<String, Actor> newMap = componentCopy.getSubComponentsForModification(frameNumber);
			Map<String, Actor> value = entry.getValue();
			for (Map.Entry<String, Actor> subComponent : value.entrySet()) {
				if (!newMap.containsKey(subComponent.getKey())) {
					newMap.put(subComponent.getKey(), subComponent.getValue().createCopy());
				}
			}
		}

		return componentCopy;
	}

	public void setVisibilityAt(long frame, int alphaAtFrame) {
		VisibilityData data = new VisibilityData();
		if (alphaAtFrame == 0) {
			data.setVisible(false);
			data.setAlpha(0);
		} else {
			data.setVisible(true);
			data.setAlpha(alphaAtFrame);
		}
		this.frameToVisibilityMap.put(frame, data);
	}

	public void setVisibleAt(long frame, boolean visible) {
		this.setVisibilityAt(frame, visible ? 255 : 0);
	}

	private void addComponent(ActorPlaceHolder newChild, String newName, long frameNumber) {
		List<LDrawFileLine> linesAt = this.getComponentLinesForModification(frameNumber);
		linesAt.add(newChild);
		Actor nc = CentralCasting.getActorForReference(newChild.getActorId());
		Actor oldParent = nc.getParent(frameNumber);
		if (oldParent != null) {
			oldParent.removeComponent(nc, frameNumber);
		}
		nc.removeFromParentFile(frameNumber);
		nc.addParent(this, frameNumber);
		this.getSubComponentsForModification(frameNumber).put(newName, nc);
		return;
	}

	protected String getNameForComponent(Actor target, long frameNumber) {
		Map<String, Actor> componentsAt = this.getSubComponents(frameNumber);
		String name = null;
		for (Map.Entry<String, Actor> entry : componentsAt.entrySet()) {
			if (entry.getValue().equals(target)) {
				name = entry.getKey();
			}
			if (name != null) {
				break;
			}
		}
		return name;
	}

	private ActorPlaceHolder removeComponent(Actor target, long frameNumber) {
		String name = this.getNameForComponent(target, frameNumber);
		return this.removeComponent(name, frameNumber);
	}

	private ActorPlaceHolder removeComponent(String name, long frameNumber) {
		List<LDrawFileLine> linesAt = this.getComponentLinesForModification(frameNumber);
		Map<String, Actor> componentsAt = this.getSubComponentsForModification(frameNumber);
		Actor child = componentsAt.remove(name);

		for (LDrawFileLine line : linesAt) {
			if (line instanceof ActorPlaceHolder) {
				ActorPlaceHolder ph = (ActorPlaceHolder) line;
				if (ph.getActorId().equals(child.getActorId())) {
					linesAt.remove(ph);
					return ph;
				}
			}
		}

		return null;
	}

	public void addSubComponentWithName(Actor addend,
			String identifierName, long frame) {
		this.addComponent(
				new ActorPlaceHolder(identifierName, CentralCasting.getReferenceForActor(addend)),
				identifierName,
				frame);
		return;
	}

	public void initializePositions() {
		if (!this.frameToPositionMap.isEmpty()) {
			return;
		}
		TransformationMatrix thisPosition = null;
		for (LDrawFileLine fileLine : this.componentLines.get(0L)) {
			if (fileLine instanceof SubFileReference) {
				SubFileReference ref = (SubFileReference) fileLine;
				thisPosition = ref.getTransformationMatrix();
			}
			if (thisPosition != null) {
				break;
			}
		}
		if (thisPosition == null) {
			thisPosition = new TransformationMatrix();
		}
		TransformationMatrix inversePosition = thisPosition.inverse();
		for (LDrawFileLine fileLine : this.componentLines.get(0L)) {
			if (fileLine instanceof ActorPlaceHolder) {
				ActorPlaceHolder ph = (ActorPlaceHolder) fileLine;
				Actor child = CentralCasting.getActorForReference(ph.getActorId());
				child.initializePositions();
				TransformationData data = child.dataAt(0L);
				TransformationMatrix childM = data.getTransformation();
				TransformationMatrix relativePosition = Transformer.transform(childM, inversePosition);
				child.internalSetData(0L, new TransformationData(relativePosition));
			} else {
				Transformer.transform(fileLine, inversePosition);
			}
		}
		this.internalSetData(0L, new TransformationData(thisPosition));
	}
}
