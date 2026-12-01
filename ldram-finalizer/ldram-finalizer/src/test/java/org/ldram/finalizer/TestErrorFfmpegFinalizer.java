/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.finalizer;

import java.io.IOException;
import java.util.List;

import org.ldram.common.util.NativeCommandResults;

public class TestErrorFfmpegFinalizer extends TestFfmpegFinalizer {

	@Override
	protected NativeCommandResults processCommand(List<String> commands)
			throws IOException {
		// TODO Auto-generated method stub
		super.processCommand(commands);
		NativeCommandResults retVal = new NativeCommandResults(12, "Bad data", null, "Error encountered", null);
		return retVal;
	}

}
