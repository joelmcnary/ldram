/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.scene;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.Stack;
import java.util.TreeMap;

import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.ldram.common.ldram.file.ActorLine;
import org.ldram.common.ldram.file.ActorPlaceHolder;
import org.ldram.common.ldram.file.ObjectEndLine;
import org.ldram.common.ldram.file.SceneExtensionHandler;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.common.ldraw.util.LDrawFileWriter;
import org.ldram.common.ldraw.util.LDrawLineType;
import org.ldram.pce.camera.CameraCommands;
import org.ldram.pce.camera.CameraGlobePosition;
import org.ldram.pce.camera.CameraLookAt;
import org.ldram.pce.camera.CameraPosition;

public class Scene {

	public static final String CAMERA_GLOBE = "CAMERA_GLOBE";
	public static final String CAMERA_LOOKAT = "CAMERA_LOOKAT";
	public static final String CAMERA = "CAMERA";

	static {
		SceneExtensionHandler.register();
	}

	private ProjectFile sceneFile;
	private SortedMap<Long, CameraCommands> cameraCommands = new TreeMap<Long, CameraCommands>();
	private SortedMap<Long, Map<String, Actor>> rootComponents = new TreeMap<Long, Map<String, Actor>>();
	private Map<String, Actor> cameraMap = new HashMap<String, Actor>();
	private Map<LDrawFile, FileActor> actorMap = new HashMap<LDrawFile, FileActor>();
	private LDrawFile primarySceneFile;
	private Actor scene;
	private static final TransformationMatrix WORLD_MATRIX = new TransformationMatrix();

	public Scene() {
		cameraMap.put(CAMERA, new CameraPosition(this));
		cameraMap.put(CAMERA_LOOKAT, new CameraLookAt(this));
		cameraMap.put(CAMERA_GLOBE, new CameraGlobePosition(this));
		this.setCameraCommandsAt(0L, new CameraCommands());
	}

	public void loadScene(File parentFile, String fileName) throws IOException {
		File inputFile = new File(parentFile, fileName);
		this.loadScene(inputFile);
	}

	public void loadScene(File inputFile) throws IOException {
		sceneFile = LDrawFileReader.readProjectFile(inputFile);
		this.determinePrimarySceneFile();
		this.extractActors();
		this.decomponentFiles();
	}

	private void decomponentFiles() {
		for (LDrawFile file : sceneFile.getSubFiles()) {
			actorMap.put(file, FileActor.createFor(file, 0L));
		}
	}

	private void determinePrimarySceneFile() {
		Graph<LDrawFile, DefaultEdge> g = this.generateSceneGraph();
		Set<LDrawFile> sources = SceneUtil.getSources(g);
		for (LDrawFile file : sceneFile.getSubFiles()) {
			if (primarySceneFile == null && sources.contains(file)) {
				primarySceneFile = file;
				break;
			}
		}
	}

	public void writeSceneFrame(File outputFile, long frameNumber)
			throws IOException {
		ProjectFile tempScene = this.populateActors(frameNumber);
		LDrawFileWriter.writeFile(tempScene, outputFile);
	}

	public void writeSceneFrame(String fileName, long frameNumber)
			throws IOException {
		this.writeSceneFrame(new File(fileName), frameNumber);
	}

	public Graph<LDrawFile, DefaultEdge> generateSceneGraph() {
		Graph<LDrawFile, DefaultEdge> sceneGraph = new DefaultDirectedGraph<>(
				DefaultEdge.class);

		for (LDrawFile file : sceneFile.getSubFiles()) {
			sceneGraph.addVertex(file);
		}

		for (LDrawFile file : sceneFile.getSubFiles()) {
			for (LDrawFileLine line : file.getFileLineList()) {
				if (line.getLineType() == LDrawLineType.SUB_FILE_REFERENCE) {
					SubFileReference ref = (SubFileReference) line;
					LDrawFile referencedFile = sceneFile
							.getFile(ref.getSubFileName());
					if (referencedFile != null) {
						sceneGraph.addEdge(file, referencedFile);
					}
				}
			}
		}

		return sceneGraph;
	}

	private ProjectFile populateActors(long frameNumber) {
		ProjectFile newScene = new ProjectFile();
		for (LDrawFile file : sceneFile.getSubFiles()) {
			LDrawFile newFile = new LDrawFile();
			newScene.addFile(newFile);

			List<LDrawFileLine> newFileLineList = new java.util.ArrayList<LDrawFileLine>();
			for (LDrawFileLine line : file.getFileLineList()) {
				newFileLineList.add(line);
			}

			FileActor fnc = this.actorMap.get(file);
			for (ActorPlaceHolder placeHolder : fnc
					.getComponents(frameNumber)) {
				Actor component = CentralCasting
						.getActorForReference(
								placeHolder.getActorId());
				if (component != null) {
					String name = this.getNameForComponent(component,
							frameNumber);
					component.populateComponentToList(newFileLineList, name,
							WORLD_MATRIX, frameNumber);
				}
			}

			newFile.setFileLineList(newFileLineList);
		}
		return newScene;
	}

	private void extractActors() {
		for (LDrawFile file : sceneFile.getSubFiles()) {
			List<LDrawFileLine> newFileLineList = new java.util.ArrayList<LDrawFileLine>();
			Stack<ActorPlaceHolder> actorStack = new Stack<ActorPlaceHolder>();
			for (LDrawFileLine line : file.getFileLineList()) {
				if (line instanceof ActorLine) {
					Actor newComponent = new Actor();
					ActorLine ncLine = (ActorLine) line;
					newComponent.setMultiLined(ncLine.isMultiLined());
					newComponent.setRotationPoint(ncLine.getRotationPoint());
					newComponent.setIsaList(ncLine.getIsaList());
					newComponent.setActorName(ncLine.getActorName());
					ActorPlaceHolder ph = new ActorPlaceHolder(
							ncLine.getActorName(),
							CentralCasting.getReferenceForActor(
									newComponent));
					this.handleLine(ph, actorStack, newFileLineList);
					actorStack.push(ph);
				} else if (line instanceof ObjectEndLine) {
					this.processActor(actorStack,
							newFileLineList);
				} else {
					this.handleLine(line, actorStack, newFileLineList);
					if (!actorStack.isEmpty() && !CentralCasting
							.getActorForReference(actorStack
									.peek().getActorId())
							.isMultiLined()) {
						this.processActor(actorStack,
								newFileLineList);
					}
				}
			}

			file.setFileLineList(newFileLineList);
		}

		this.treeActors();
	}

	// Inlines named components that have elements that reference
	// sub files that also contain named components.
	private void treeActors() {
		Graph<LDrawFile, DefaultEdge> sceneGraph = this.generateSceneGraph();
		Set<LDrawFile> sources = SceneUtil.getSources(sceneGraph);
		for (LDrawFile source : sources) {
			this.treeActors(source, null);
		}
		this.createSceneComponent();
		for (LDrawFile source : sources) {
			this.registerActors(source);
		}
		for (Actor c : this.rootComponents.get(0L).values()) {
			c.initializePositions();
		}
	}

	private void createSceneComponent() {
		scene = new RootActor();
		scene.setActorName("SCENE");
		this.getRootComponentsForModification(0L).put("SCENE", scene);
		for (LDrawFileLine line : primarySceneFile.getFileLineList()) {
			scene.addComponentLine(line, 0L);
			if (line instanceof ActorPlaceHolder) {
				ActorPlaceHolder ph = (ActorPlaceHolder) line;
				scene.addSubComponent(
						CentralCasting.getActorForReference(
								ph.getActorId()),
						ph.getActorName(), 0L);
			}
		}
		List<LDrawFileLine> newFileLineList = new ArrayList<LDrawFileLine>();
		newFileLineList.add(new ActorPlaceHolder("SCENE",
				CentralCasting.getReferenceForActor(scene)));
		primarySceneFile.setFileLineList(newFileLineList);
	}

	private void registerActors(LDrawFile source) {
		for (LDrawFileLine line : source.getFileLineList()) {
			if (line instanceof ActorPlaceHolder) {
				ActorPlaceHolder placeholder = (ActorPlaceHolder) line;
				String name = placeholder.getActorName();
				Actor component = CentralCasting
						.getActorForReference(
								placeholder.getActorId());

				this.getRootComponentsForModification(0L).put(name, component);
			}
		}

	}

	private void treeActors(LDrawFile file,
			Actor parentComponent) {
		for (LDrawFileLine fileLine : file.getFileLineList()) {
			if (fileLine instanceof ActorPlaceHolder) {
				ActorPlaceHolder placeHolder = (ActorPlaceHolder) fileLine;
				Actor component = CentralCasting
						.getActorForReference(
								placeHolder.getActorId());
				String initialName = placeHolder.getActorName();
				if (parentComponent != null) {
					parentComponent.addSubComponent(component, initialName, 0L);
				}
				List<LDrawFileLine> newComponentList = new ArrayList<LDrawFileLine>();
				for (LDrawFileLine componentLine : component
						.getComponentLines(0L)) {
					if (componentLine
							.getLineType() == LDrawLineType.SUB_FILE_REFERENCE) {
						SubFileReference ref = (SubFileReference) componentLine;
						LDrawFile referencedFile = sceneFile
								.getFile(ref.getSubFileName());
						if (referencedFile != null
								&& this.doesFileContainActor(
										referencedFile)) {
							Graph<LDrawFile, DefaultEdge> g = this
									.generateSceneGraph();
							Set<LDrawFile> referencers = SceneUtil.getSources(g,
									referencedFile);
							if (referencers.size() > 1) {
								referencedFile = this.copyAndRepoint(ref,
										referencedFile);
							}
							this.treeActors(referencedFile, component);
						}
					}
					newComponentList.add(componentLine);
				}
				component.setComponentLines(newComponentList, 0L);
			}
		}
	}

	private LDrawFile copyAndRepoint(SubFileReference ref,
			LDrawFile referencedFile) {
		int number = 1;
		String name = referencedFile.getFileName();
		String newName = name + String.valueOf(number++);
		while (sceneFile.containsFile(newName)) {
			newName = name + String.valueOf(number++);
		}
		ref.setSubFileName(newName);
		LDrawFile newFile = sceneFile.duplicateFile(referencedFile, newName);
		return newFile;
	}

	private boolean doesFileContainActor(LDrawFile file) {
		for (LDrawFileLine line : file.getFileLineList()) {
			if (line instanceof ActorPlaceHolder) {
				return true;
			}
		}
		return false;
	}

	private void handleLine(LDrawFileLine fileLine,
			Stack<ActorPlaceHolder> actorStack,
			List<LDrawFileLine> newFileLineList) {

		if (actorStack.isEmpty()) {
			newFileLineList.add(fileLine);
		} else {
			Actor parentComponent = CentralCasting
					.getActorForReference(
							actorStack.peek().getActorId());
			parentComponent.addComponentLine(fileLine, 0L);
		}
	}

	private void processActor(
			Stack<ActorPlaceHolder> actorStack,
			List<LDrawFileLine> newFileLineList) {

		ActorPlaceHolder component = actorStack.pop();

		if (actorStack.isEmpty()) {
			// Do nothing; named components are added to the map during the
			// treeing
			// process.
			// actorMap.put(component.getName(), component);
		} else {
			ActorPlaceHolder parentComponentPh = actorStack
					.peek();
			Actor parentComponent = CentralCasting
					.getActorForReference(
							parentComponentPh.getActorId());
			parentComponent.addSubComponent(
					CentralCasting.getActorForReference(
							component.getActorId()),
					component.getActorName(), 0L);
		}

	}

	public Actor getActor(String identifierName,
			long frameNumber) {
		Actor scene = this.getRootComponents(frameNumber).get("SCENE");
		if (cameraMap.containsKey(identifierName)) {
			return cameraMap.get(identifierName);
		} else if (scene.getSubComponents(frameNumber)
				.containsKey(identifierName)) {
			return scene.getSubComponents(frameNumber).get(identifierName);
		} else {
			return this.getRootComponents(frameNumber).get(identifierName);
		}
	}

	public CameraCommands getCameraCommands(long frameNumber) {
		if (cameraCommands.isEmpty()) {
			this.setCameraCommandsAt(0L, new CameraCommands());
		}

		CameraCommands camera = cameraCommands.get(frameNumber);
		if (camera == null) {
			SortedMap<Long, CameraCommands> headMap = this.cameraCommands
					.headMap(frameNumber);
			camera = headMap.get(headMap.lastKey());
		}

		return camera;
	}

	public CameraCommands getCameraCommandsForUpdate(long frameNumber) {
		if (cameraCommands.isEmpty()) {
			this.setCameraCommandsAt(0L, new CameraCommands());
		}

		CameraCommands camera = cameraCommands.get(frameNumber);
		if (camera == null) {
			SortedMap<Long, CameraCommands> headMap = this.cameraCommands
					.headMap(frameNumber);
			camera = headMap.get(headMap.lastKey());
			camera = new CameraCommands(camera);
			this.setCameraCommandsAt(frameNumber, camera);
		}

		return camera;

	}

	public void setCameraCommandsAt(long frame, CameraCommands cameraCommands) {
		this.cameraCommands.put(frame, cameraCommands);

	}

	public Map<String, Actor> getRootComponents(long frameNumber) {
		if (rootComponents.isEmpty()) {
			this.rootComponents.put(0L, new HashMap<String, Actor>());
		}
		Map<String, Actor> componentMap = rootComponents
				.get(frameNumber);
		if (componentMap == null) {
			SortedMap<Long, Map<String, Actor>> headMap = this.rootComponents
					.headMap(frameNumber);
			componentMap = headMap.get(headMap.lastKey());
		}

		return componentMap;
	}

	public void addRootComponent(Actor subComponent, String name,
			long frameNumber) {
		Map<String, Actor> componentMap = this
				.getRootComponentsForModification(frameNumber);
		componentMap.put(name, subComponent);
	}

	private Map<String, Actor> getRootComponentsForModification(
			long frameNumber) {
		if (rootComponents.isEmpty()) {
			this.rootComponents.put(0L, new HashMap<String, Actor>());
		}
		Map<String, Actor> componentMap = rootComponents
				.get(frameNumber);
		if (componentMap != null) {
			return componentMap;
		} else {
			Map<String, Actor> componentsToCopy = this
					.getRootComponents(frameNumber);
			componentMap = new HashMap<String, Actor>(
					componentsToCopy);
			rootComponents.put(frameNumber, componentMap);
		}

		return componentMap;
	}

	protected String getNameForComponent(Actor target,
			long frameNumber) {
		Map<String, Actor> componentsAt = this
				.getRootComponents(frameNumber);
		String name = null;
		for (Map.Entry<String, Actor> entry : componentsAt
				.entrySet()) {
			if (entry.getValue().equals(target)) {
				name = entry.getKey();
			}
			if (name != null) {
				break;
			}
		}
		return name;
	}
}
