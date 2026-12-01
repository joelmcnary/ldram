/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2006 Joel McNary
 */
package org.ldram.common.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

class InputStreamEater implements Runnable {
	private InputStream is;
	private StringBuffer output;
	private Throwable error;
	private java.util.List<NativeCommandProcessListener> listeners;

	public InputStreamEater(InputStream is, StringBuffer output,
			java.util.List<NativeCommandProcessListener> listenerList) {
		this.is = is;
		this.output = output;
		this.listeners = listenerList;

	}

	public void run() {
		try {
			final InputStreamReader anOutISReader = new InputStreamReader(is, StandardCharsets.UTF_8);
			final BufferedReader anOutReader = new BufferedReader(anOutISReader);

			String aLine = anOutReader.readLine();
			while (aLine != null) {
				this.notifyLine(aLine);
				output.append(aLine);
				output.append(System.getProperty("line.separator"));
				aLine = anOutReader.readLine();
			}
			is.close();
		} catch (IOException ioe) {
			error = ioe;
			this.notifyError(ioe);
			return;
		}
	}

	public String getOutput() {
		return output.toString();
	}

	public Throwable getError() {
		return error;
	}

	private void notifyError(Throwable t) {
		for (NativeCommandProcessListener listener : listeners) {
			listener.exceptionThrown(t);
		}
	}

	private void notifyLine(String line) {
		for (NativeCommandProcessListener listener : listeners) {
			listener.lineRead(line);
		}
	}

}
