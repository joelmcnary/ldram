/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.scene;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.graphics.TransformationMatrix;

public class SceneUtil {

	public static Actor findCommonAncestor(
			Actor component1, Actor component2, long frame) {
		Actor possibleParent = component2;
		while (possibleParent != null && !SceneUtil.isParent(possibleParent, component1, frame)) {
			possibleParent = possibleParent.getParent(frame);
		}
		return possibleParent;
	}

	private static boolean isParent(Actor possibleParent,
			Actor componentToCheck, long frame) {
		Actor isParent = componentToCheck;
		while (isParent != null) {
			if (isParent == possibleParent) {
				return true;
			} else {
				isParent = isParent.getParent(frame);
			}
		}
		return false;
	}

	public static List<Actor> findPath(Actor ancestor,
			Actor component, long frame) {
		List<Actor> componentPath = new ArrayList<Actor>();
		Actor testComponent = component;
		while (testComponent != null && !testComponent.equals(ancestor)) {
			componentPath.add(0, testComponent);
			testComponent = testComponent.getParent(frame);
		}
		return componentPath;
	}

	public static List<Actor> getPath(Actor component,
			long frame) {
		return SceneUtil.findPath(null, component, frame);
	}

	public static List<TransformationMatrix> getTransformationMatrices(
			List<Actor> componentPath, long frame) {
		List<TransformationMatrix> result = new ArrayList<TransformationMatrix>();
		for (Actor nc : componentPath) {
			result.add(nc.getMatrixAt(frame));
		}
		return result;
	}

	public static List<TransformationMatrix> getInverseTransformationMatrices(
			List<Actor> componentPath, long frame) {
		List<TransformationMatrix> result = new ArrayList<TransformationMatrix>();
		for (Actor nc : componentPath) {
			result.add(nc.getMatrixAt(frame).inverse());
		}
		return result;
	}

	public static Set<LDrawFile> getSources(Graph<LDrawFile, DefaultEdge> g) {
		Set<LDrawFile> retVal = new HashSet<>();
		g.vertexSet().stream()
				.filter(key -> g.incomingEdgesOf(key).size() == 0)
				.forEach(key -> retVal.add(key));
		return retVal;
	}

	public static Set<LDrawFile> getSources(Graph<LDrawFile, DefaultEdge> g,
			LDrawFile referencedFile) {
		Set<DefaultEdge> edges = g.incomingEdgesOf(referencedFile);
		Set<LDrawFile> retVal = new HashSet<>();
		edges.stream().forEach(edge -> retVal.add(g.getEdgeSource(edge)));
		return retVal;
	}

}
