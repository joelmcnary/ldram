/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.semantics;

public class TimeFunction {

	private double fps;
	private Long frame = null;

	private java.util.List<Double> times = new java.util.ArrayList<Double>();

	public TimeFunction(double framesPerSecond) {
		fps = framesPerSecond;
	}

	public void addTime(Double aTime) {
		times.add(aTime);
	}

	public Long getFrame() {
		if (frame == null) {
			double seconds = 0;
			switch (times.size()) {
			case 3:
				seconds += (times.remove(0) * 3600);
				seconds += (times.remove(0) * 60);
				seconds += times.remove(0);
				break;

			case 2:
				seconds += (times.remove(0) * 60);
				seconds += times.remove(0);
				break;

			case 1:
				seconds += times.remove(0);
				break;

			default:
				break;
			}
			frame = (long) (seconds * fps);
		}
		return frame;
	}

	public void setFrame(Long aFrame) {
		frame = aFrame;
	}
}
