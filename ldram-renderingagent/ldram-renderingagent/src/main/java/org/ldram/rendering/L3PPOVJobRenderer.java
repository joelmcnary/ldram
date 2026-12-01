/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.rendering;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.ldram.rendering.instructions.RenderingJobInstructions;
import org.ldram.rendering.util.RenderingEnvironment;

public class L3PPOVJobRenderer extends AbstractPOVJobRenderer {

	private static final String CAMERA_GLOBE_POSITION_OPTION = "-cg";
	private static final String CAMERA_ASPECT_RATION_OPTION = "-car";
	private static final String LGEO_OPTION = "-lgeo";
	private static final String OVERWRITE_OPTION = "-o";
	private static final String FLOOR_OPTION = "-f";
	private static final String BACKGROUND_OPTION = "-b";
	private static final String BUMPS_OPTION = "-bu";
	private static final String SEAM_WIDTH_OPTION = "-sw";
	private static final String QUALITY_OPTION = "-q";
	private static final String LIGHT_GLOBE_POSITION_OPTION = "-lg";

	@Override
	protected void createPOVFile(RenderingJobInstructions instructions, String outputPOVFileName) throws IOException {
		String defaultCameraGlobePosition = "45,45,0";
		String[] defaultLightGlobePositions = new String[] { "45,0,0", "30,120,0", "60,-120,0" };
		String ldrawDir = RenderingEnvironment.getLDrawDir();
		boolean shouldAddLGEOOption = false;

		List<String> commands = new ArrayList<>();
		File ldrawFile = this.prepareLdrawFileForRendering(instructions);
		String ldrawFileName = ldrawFile.getCanonicalPath();
		commands.add(ldrawFileName);
		commands.add(outputPOVFileName);
		if (StringUtils.isBlank(instructions.getCameraCommands())) {
			commands.add(CAMERA_GLOBE_POSITION_OPTION + defaultCameraGlobePosition);
		} else {
			commands.addAll(this.decomposeCommands(instructions.getCameraCommands()));
		}
		for (String lightGlobePosition : defaultLightGlobePositions) {
			commands.add(LIGHT_GLOBE_POSITION_OPTION + lightGlobePosition);
		}
		if (!StringUtils.isEmpty(instructions.getFloorType())) {
			commands.add(FLOOR_OPTION + instructions.getFloorType());
		}
		if (!StringUtils.isEmpty(instructions.getBackgroundColor())) {
			commands.add(BACKGROUND_OPTION + instructions.getBackgroundColor());
		}
		commands.add(SEAM_WIDTH_OPTION + instructions.getSeamWidth());
		commands.add(QUALITY_OPTION + instructions.getQuality());
		commands.add(BUMPS_OPTION);

		commands.add(CAMERA_ASPECT_RATION_OPTION + this.formatAspectRatio(instructions));
		if (shouldAddLGEOOption) {
			commands.add(LGEO_OPTION);
		}
		commands.add(OVERWRITE_OPTION);

		String[] envp = new String[] { "LDRAWDIR=" + ldrawDir };

		String l3pFileName = RenderingEnvironment.getL3PApplicationFileName();
		this.executeExternalCommand(l3pFileName, commands, envp);

		this.cleanupCopiedLdrawFile(instructions, ldrawFile);
	}

	private Collection<String> decomposeCommands(String commands) {
		String[] options = commands.split(" ");
		return Arrays.asList(options);
	}

}
