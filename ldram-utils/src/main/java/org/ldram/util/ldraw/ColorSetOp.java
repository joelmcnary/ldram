/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.util.ldraw;

import java.awt.Color;
import java.util.Iterator;
import java.util.Set;

public class ColorSetOp extends PointFilter {

	private Set<Color> colorSet;

	public ColorSetOp(Set<Color> aColorSet) {
		colorSet = aColorSet;
	}

	public int filterRGB(int x, int y, int pixel) {
		Color aColor = new Color(pixel);
		Color closestColor = this.findClosestColor(aColor);
		return closestColor.getRGB();
	}

	public Color findClosestColor(Color input) {
		Color closestColor = input;
		long distance = Long.MAX_VALUE;
		// System.out.println("--------------------------------");
		for (Iterator<Color> i = colorSet.iterator(); i.hasNext();) {
			Color test = i.next();
			long testDistance = this.findDistance(input, test);

			// System.out.println("Distance from " + input + " to " + test + ": " +
			// testDistance);

			if (testDistance < distance) {
				closestColor = test;
				distance = testDistance;
			}
		}

		// System.out.println("Closest Color is : " + closestColor);

		return closestColor;

	}

	private long findDistance(Color input, Color test) {
		int red1 = input.getRed();
		int red2 = test.getRed();
		int dr = red2 - red1;

		int green1 = input.getGreen();
		int green2 = test.getGreen();
		int dg = green2 - green1;

		int blue1 = input.getBlue();
		int blue2 = test.getBlue();
		int db = blue2 - blue1;

		long result = (dr * dr) + (dg * dg) + (db * db);

		return result;
	}

}
