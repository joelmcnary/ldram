/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.common.ldraw.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LDrawParseResult<T> {

	private final T value;
	private final List<LDrawParseIssue> issues;

	public LDrawParseResult(T value, List<LDrawParseIssue> issues) {
		this.value = value;
		this.issues = issues == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(issues));
	}

	public T getValue() {
		return value;
	}

	public List<LDrawParseIssue> getIssues() {
		return issues;
	}

	public boolean hasErrors() {
		for (LDrawParseIssue issue : issues) {
			if (issue.getSeverity() == LDrawParseIssue.Severity.ERROR) {
				return true;
			}
		}
		return false;
	}

}
