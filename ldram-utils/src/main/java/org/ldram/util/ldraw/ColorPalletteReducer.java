/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.util.ldraw;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Set;

import javax.imageio.ImageIO;

public class ColorPalletteReducer {

	// /**
	// * @param args
	// * @throws IOException
	// */
	// public static void main(String[] args) throws IOException {
	// Set<Color> aSet = new HashSet<Color>();
	// addColorToSet(aSet, "212121");
	// addColorToSet(aSet, "FFDC00");
	// addColorToSet(aSet, "635F52");
	// addColorToSet(aSet, "F96000");
	// addColorToSet(aSet, "0000FF");
	//
	// File in = new File("C:\\Documents and Settings\\jmcnary\\My Documents\\My
	// Pictures\\CircuitPattern2.bmp");
	// File o = new File("C:\\Documents and Settings\\jmcnary\\My Documents\\My
	// Pictures\\CircuitPattern3.bmp");
	// BufferedImage image = readImageFromFile(in);
	// BufferedImage out = reduceImage(image, aSet);
	// writeImageToFile(out, o);
	//
	// }

	public static void addColorToSet(Set<Color> colorSet, String color) {
		colorSet.add(stringToColor(color));
	}

	private static Color stringToColor(String aString) {
		return new Color(Integer.parseInt(aString, 16));
	}

	public static BufferedImage readImageFromFile(java.io.File aFile) throws IOException {
		return ImageIO.read(aFile);
	}

	public static void writeImageToFile(BufferedImage output, File file) throws IOException {
		ImageIO.write(output, "BMP", file);
	}

	public static BufferedImage reduceImage(BufferedImage anImage, Set<Color> colorSet) {

		BufferedImage dstImage = null;
		ColorSetOp op = new ColorSetOp(colorSet);
		return op.filter(anImage, dstImage);

	}
}
