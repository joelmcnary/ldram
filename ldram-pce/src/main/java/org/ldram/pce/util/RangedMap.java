/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * A Map that maps a range to an object. For example, if an object is mapped
 * from 2 to 5, then calling get(2), get(3), get(4), and get(5) will return the
 * object, without having to specifically map it to all those keys manually.
 * 
 * @author Joel
 */
public class RangedMap<T extends Comparable<T>, K> {

	private NavigableMap<T, List<K>> startMap = new TreeMap<T, List<K>>();
	private NavigableMap<T, List<K>> endMap = new TreeMap<T, List<K>>();
	private Map<K, List<T>> objectMap = new HashMap<K, List<T>>();
	private Map<T, List<K>> pointMap = new HashMap<T, List<K>>();

	public void put(T start, T end, K value) {
		if (start.equals(end)) {
			this.addToMap(pointMap, start, value);
		} else {
			this.addToMap(startMap, start, value);
			this.addToMap(endMap, end, value);
		}
		this.addToMap(objectMap, value, start);
		this.addToMap(objectMap, value, end);
	}

	private <R extends Object, S extends Object> void addToMap(Map<R, List<S>> map, R key, S value) {
		List<S> list = map.get(key);
		if (list == null) {
			list = new ArrayList<S>();
			map.put(key, list);
		}
		list.add(value);
	}

	public List<K> get(T key) {
		List<K> startsBefore = this.getStartsBefore(key);
		List<K> endsAfter = this.getEndsAfter(key);
		List<K> pointsAt = this.pointMap.get(key);
		startsBefore.retainAll(endsAfter);
		if (pointsAt != null) {
			startsBefore.addAll(pointsAt);
		}
		return startsBefore;
	}

	private List<K> getEndsAfter(T key) {
		Map<T, List<K>> endsAfter = endMap.tailMap(key, false);
		return this.extractElements(endsAfter);
	}

	private List<K> getStartsBefore(T key) {
		Map<T, List<K>> startsBefore = startMap.headMap(key, true);
		return this.extractElements(startsBefore);
	}

	private List<K> extractElements(Map<T, List<K>> extractFrom) {
		List<K> retValue = new ArrayList<K>();
		for (List<K> value : extractFrom.values()) {
			retValue.addAll(value);
		}
		return retValue;
	}

}
