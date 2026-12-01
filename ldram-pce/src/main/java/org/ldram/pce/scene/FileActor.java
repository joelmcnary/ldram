/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.scene;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

import org.ldram.common.ldram.file.ActorPlaceHolder;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;

public class FileActor {

	private LDrawFile parentFile;
	private SortedMap<Long, List<ActorPlaceHolder>> componentList = new TreeMap<Long, List<ActorPlaceHolder>>();

	public FileActor(LDrawFile file, long frame) {
		java.util.Iterator<LDrawFileLine> iter = file.getFileLineList().iterator();
		while (iter.hasNext()) {
			LDrawFileLine line = iter.next();
			if (line instanceof ActorPlaceHolder) {
				this.addComponentLine((ActorPlaceHolder) line, frame);
				iter.remove();
			}
		}
		this.parentFile = file;
	}

	public static FileActor createFor(LDrawFile aFile, long frame) {
		return new FileActor(aFile, frame);
	}

	public List<ActorPlaceHolder> getComponents(long frame) {
		return this.componentLinesAt(frame);
	}

	private List<ActorPlaceHolder> getComponentLinesForModification(long frameNumber) {
		if (componentList.isEmpty()) {
			this.componentList.put(0L, new ArrayList<ActorPlaceHolder>());
		}
		List<ActorPlaceHolder> lines = componentList.get(frameNumber);
		if (lines != null) {
			return lines;
		} else {
			lines = new ArrayList<ActorPlaceHolder>();
			List<ActorPlaceHolder> linesToCopy = this.componentLinesAt(frameNumber);
			for (ActorPlaceHolder line : linesToCopy) {
				ActorPlaceHolder ncph = (ActorPlaceHolder) line;
				line = ncph.createCopy();
				lines.add(line);
			}
			componentList.put(frameNumber, lines);
		}

		return lines;

	}

	private List<ActorPlaceHolder> componentLinesAt(long frameNumber) {
		if (componentList.isEmpty()) {
			this.componentList.put(0L, new ArrayList<ActorPlaceHolder>());
		}
		List<ActorPlaceHolder> lines = componentList.get(frameNumber);
		if (lines == null) {
			SortedMap<Long, List<ActorPlaceHolder>> headMap = this.componentList.headMap(frameNumber);
			lines = headMap.get(headMap.lastKey());
		}

		return lines;
	}

	/**
	 * @param componentLines the componentLines to set
	 */
	public void addComponentLine(ActorPlaceHolder componentLine, long frameNumber) {
		this.getComponentLinesForModification(frameNumber).add(componentLine);
		CentralCasting.getActorForReference(componentLine.getActorId()).addToParentFile(this,
				frameNumber);
	}

	public LDrawFile getParentFile() {
		return parentFile;
	}

	public void removeComponent(Actor nc, long frame) {
		List<ActorPlaceHolder> components = this.getComponentLinesForModification(frame);
		Iterator<ActorPlaceHolder> iter = components.iterator();
		while (iter.hasNext()) {
			ActorPlaceHolder ncph = iter.next();
			if (ncph.getActorId().equals(nc.getActorId())) {
				iter.remove();
			}
		}
	}

}
