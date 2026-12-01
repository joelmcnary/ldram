/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.rendering;

import java.io.File;
import java.io.IOException;

import org.apache.commons.lang3.StringUtils;
import org.ldram.common.ldraw.util.LDrawParseIssue;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.api.L4PConverter;
import org.ldram.l4p.api.L4PResult;
import org.ldram.l4p.camera.LightSpec;
import org.ldram.l4p.cli.L4PCliParser;
import org.ldram.rendering.instructions.RenderingJobInstructions;
import org.ldram.rendering.util.RenderingEnvironment;

import lombok.extern.slf4j.Slf4j;

/**
 * In-process LDraw-to-POV-Ray renderer backed by {@link L4PConverter},
 * eliminating the native {@code l3p} executable dependency while preserving
 * full parity with {@link L3PPOVJobRenderer} and caching LDraw library parts
 * across rendered frames.
 */
@Slf4j
public class L4PPOVJobRenderer extends AbstractPOVJobRenderer {

	private final L4PConverter converter;

	public L4PPOVJobRenderer() {
		this(new L4PConverter());
	}

	public L4PPOVJobRenderer(L4PConverter converter) {
		this.converter = converter == null ? new L4PConverter() : converter;
	}

	public L4PConverter getConverter() {
		return converter;
	}

	@Override
	protected void createPOVFile(RenderingJobInstructions instructions, String outputPOVFileName) throws IOException {
		File ldrawFile = this.prepareLdrawFileForRendering(instructions);
		try {
			L4PConfig config = buildConfig(instructions, ldrawFile, outputPOVFileName);
			L4PResult result = this.converter.convert(config);
			for (LDrawParseIssue issue : result.getDiagnostics()) {
				if (issue.getSeverity() == LDrawParseIssue.Severity.ERROR) {
					log.error("L4P error: {}", issue);
				} else if (issue.getSeverity() == LDrawParseIssue.Severity.WARNING) {
					log.warn("L4P warning: {}", issue);
				} else {
					log.debug("L4P info: {}", issue);
				}
			}
			if (!result.isSuccess()) {
				throw new IOException("L4P conversion failed with " + result.getErrorCount() + " error(s) for "
						+ ldrawFile.getCanonicalPath());
			}
		} finally {
			this.cleanupCopiedLdrawFile(instructions, ldrawFile);
		}
	}

	protected L4PConfig buildConfig(RenderingJobInstructions instructions, File ldrawFile, String outputPOVFileName)
			throws IOException {
		L4PConfig config = new L4PConfig();
		config.setInputPath(ldrawFile.getCanonicalPath());
		config.setOutputPath(outputPOVFileName);

		String ldrawDir = RenderingEnvironment.getLDrawDir();
		if (!StringUtils.isBlank(ldrawDir)) {
			config.setLdrawDir(new File(ldrawDir));
		}

		if (StringUtils.isBlank(instructions.getCameraCommands())) {
			config.setCameraMode(L4PConfig.CameraMode.GLOBE);
			config.setCameraLatitude(45.0);
			config.setCameraLongitude(45.0);
			config.setCameraRadius(0.0);
		} else {
			L4PCliParser.applyOptionString(config, instructions.getCameraCommands());
		}

		config.addLight(LightSpec.globe(45.0, 0.0, 0.0, null));
		config.addLight(LightSpec.globe(30.0, 120.0, 0.0, null));
		config.addLight(LightSpec.globe(60.0, -120.0, 0.0, null));

		if (!StringUtils.isEmpty(instructions.getFloorType())) {
			L4PCliParser.applyOptionString(config, "-f" + instructions.getFloorType());
		}

		if (!StringUtils.isEmpty(instructions.getBackgroundColor())) {
			config.setBackgroundEnabled(true);
			config.setBackgroundColorSpec(instructions.getBackgroundColor());
		}

		if (!StringUtils.isBlank(instructions.getSeamWidth())) {
			config.setSeamWidth(Double.parseDouble(instructions.getSeamWidth().trim()));
		}
		if (!StringUtils.isBlank(instructions.getQuality())) {
			config.setQuality(Integer.parseInt(instructions.getQuality().trim()));
		}
		config.setBumpsEnabled(true);
		config.setCameraAspectRatio(Double.parseDouble(this.formatAspectRatio(instructions)));
		config.setOverwrite(true);
		return config;
	}

}
