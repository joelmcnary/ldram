/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.desktop;

import org.ldram.desktop.ui.LDRAMRequestor;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LDRAM {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		new LDRAM().run(args);
	}

	private void run(String[] args) {
		try {
			LDRAMCommandLineIntepreter interpreter = new LDRAMCommandLineIntepreter();
			LDRAMParameters params = interpreter.buildDataFromCommandLine(args);
			if (interpreter.isUserInterfaceGraphical()) {
				LDRAMRequestor.runRequestor(this.getProcessor(params), params);
			} else {
				this.getProcessor(params).run(params);
			}
		} catch (Throwable e) {
			log.error("Unhandled Error", e);
		}

	}

	protected LDRAMUnifiedProcessor getProcessor(LDRAMParameters params) {
		return new LDRAMUnifiedProcessor();
	}
}
