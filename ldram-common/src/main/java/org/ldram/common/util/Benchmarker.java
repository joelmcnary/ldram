/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common.util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Benchmarker {

	private static Map<String, Stack<Long>> processes = new HashMap<>();
	private static final List<String> benchmarks = new java.util.ArrayList<>();

	public static void reset() {
		benchmarks.clear();
		processes.clear();
	}

	public static void start(String processName) {
		Stack<Long> processStack = processes.get(processName);
		if (processStack == null) {
			processStack = new Stack<>();
			processes.put(processName, processStack);
		}
		processStack.push(System.currentTimeMillis());
	}

	public static void stop(String processName) {
		long end = System.currentTimeMillis();
		Stack<Long> processStack = processes.get(processName);
		if (processStack == null || processStack.isEmpty()) {
			log.debug("Unable to find start time for process {}.  Encountered at {}", processName, end);
		} else {
			long start = processStack.pop();
			Benchmarker.benchmark(processName, start, end);
		}
	}

	public static void lap(String processName) {
		long end = System.currentTimeMillis();
		Stack<Long> processStack = processes.get(processName);
		if (processStack == null || processStack.isEmpty()) {
			log.debug("Unable to find start time for process {}.  Encountered at {}", processName, end);
		} else {
			long start = processStack.peek();
			Benchmarker.benchmark(processName + " (lap)", start, end);
		}
	}

	private static void benchmark(String string, long start, long end) {
		String msg = String.format("%s,%d,%d,%d", string, start, end, (end - start));
		benchmarks.add(msg);
		log.debug("Benchmark {}", msg);
	}

	public static void recapBenchmarks() {
		log.debug("*********** Benchmark Recap ************");
		for (String msg : benchmarks) {
			log.debug("Benchmark {}", msg);
		}
	}
}
