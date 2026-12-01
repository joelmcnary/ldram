/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.finalizer.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Getter
@Setter
@Slf4j
public class FinalizerData {
	private int width;
	private int height;
	private int frameRate;
	private String imageDirectory;
	private String imageFilePattern;
	private String outputFile;
	private String audioTrack;
	private int size;

	@Override
	public String toString() {
		try {
			return new ObjectMapper().writeValueAsString(this);
		} catch (JsonProcessingException e) {
			log.trace("Cannot serialize to JSON", e);
			return super.toString();
		}
	}
}
