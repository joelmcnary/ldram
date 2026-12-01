/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.rendering;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.ldram.common.ldram.file.ActorLine;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.common.ldraw.util.LDrawLineType;
import org.ldram.common.util.CommonDirectoryManager;
import org.ldram.rendering.instructions.RenderingJobInstructions;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ImageJobRenderer implements RenderJobHandler {

	private static RenderJobHandler instance;
	private Map<String, BufferedImage> fileNameMap = new HashMap<String, BufferedImage>();

	@Override
	public void performJob(RenderingJobInstructions instructions) {
		try {
			File input = CommonDirectoryManager.getDereferencedFile(instructions.getInputFileName());
			BufferedImage canvas = this.createCanvas(instructions);
			Graphics g = canvas.createGraphics();
			Graphics2D g2d = (Graphics2D) g;
			ProjectFile pFile = LDrawFileReader.readProjectFile(input);
			LDrawFile file = pFile.getSubFiles().iterator().next();
			int alpha = 255;
			for (LDrawFileLine line : file.getFileLineList()) {
				if (line.getLineType().equals(LDrawLineType.COMMENT)) {
					if (line instanceof ActorLine) {
						alpha = ((ActorLine) line).getAlpha();
					}
				}
				if (line.getLineType()
						.equals(LDrawLineType.SUB_FILE_REFERENCE)) {
					this.drawImageToCanvas(g2d, input, (SubFileReference) line,
							alpha);
				}
			}
			g2d.dispose();
			this.outputImage(canvas, "png", CommonDirectoryManager.getDereferencedFile(instructions.getOutputImageFile()));
		} catch (Throwable e) {
			log.error("Unable to render image", e);
		}

	}

	private void outputImage(BufferedImage canvas, String string, File outputFile) throws IOException {
		File parentDir = outputFile.getParentFile();
		if (!parentDir.exists()) {
			if (!parentDir.mkdirs()) {
				throw new IOException("Unable to create directory " + parentDir.getAbsolutePath());
			}
		}
		ImageIO.write(canvas, "png", outputFile);
	}

	private BufferedImage createCanvas(RenderingJobInstructions instructions) {
		int w = instructions.getImageWidth();
		int h = instructions.getImageHeight();
		BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		return bi;
	}

	private void drawImageToCanvas(Graphics2D canvas, File input,
			SubFileReference line, int alpha) throws IOException {
		TransformationMatrix matrix = line.getTransformationMatrix();
		TransformationData tData = new TransformationData(matrix);
		RotationData rotation = tData.getRotation();
		ScaleData scale = tData.getScale();
		ThreeDPoint position = tData.getPosition();

		BufferedImage toDraw = this.loadImage(input, line);
		if (scale.changeX() || scale.changeY()) {
			toDraw = this.scale(toDraw, scale.getXScale(), scale.getXScale(),
					BufferedImage.TYPE_INT_ARGB);
		}
		if (rotation.changeYaw()) {
			toDraw = this.rotateImageDeg(toDraw, rotation.getYaw());
		}

		int drawAtX = (int) Math.round(position.getX());
		int drawAtY = (int) Math.round(position.getY());

		int offsetX = toDraw.getWidth() / 2;
		int offsetY = toDraw.getHeight() / 2;

		drawAtX -= offsetX;
		drawAtY -= offsetY;

		AlphaComposite ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
				(float) (((double) alpha) / 255.0));
		canvas.setComposite(ac);

		canvas.drawImage(toDraw, drawAtX, drawAtY, null);
	}

	private BufferedImage loadImage(File input, SubFileReference line)
			throws IOException {
		String fileName = line.getSubFileName();
		if (!fileNameMap.containsKey(fileName)) {
			File imageFile = new File(fileName);
			if (!imageFile.exists()) {
				log.debug("Absolute File {} does not exist.  Looking relative to input directory.", fileName);
				File parentDir = input.getParentFile();
				imageFile = new File(parentDir, fileName);
			}
			if (!imageFile.exists()) {
				log.error("File {} does not exist.", imageFile.getAbsolutePath());
				throw new IOException("File does not exist: " + imageFile.getAbsolutePath());
			}
			BufferedImage bi = ImageIO.read(imageFile);
			fileNameMap.put(fileName, bi);
		}
		return fileNameMap.get(fileName);
	}

	public BufferedImage scale(java.awt.Image source, double xScale,
			double yScale, int imageType) {
		int w = (int) (source.getWidth(null) * xScale);
		int h = (int) (source.getHeight(null) * yScale);
		BufferedImage bi = new BufferedImage(w, h, imageType);
		Graphics2D g2d = bi.createGraphics();
		AffineTransform at = AffineTransform.getScaleInstance(xScale, yScale);
		g2d.drawRenderedImage((RenderedImage) source, at);
		g2d.dispose();
		return bi;
	}

	public BufferedImage rotateImageDeg(java.awt.Image inputImage,
			double degrees) {
		double radians = Math.toRadians(degrees);
		return this.rotateImageRad(inputImage, radians);
	}

	public BufferedImage rotateImageRad(java.awt.Image inputImage,
			double radians) {
		double sin = Math.abs(Math.sin(radians));
		double cos = Math.abs(Math.cos(radians));
		int w = inputImage.getWidth(null);
		int h = inputImage.getHeight(null);
		int neww = (int) (w * cos + h * sin);
		int newh = (int) (h * cos + w * sin);
		BufferedImage outputImage = new BufferedImage(neww, newh,
				BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = outputImage.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.translate((neww - w) / 2, (newh - h) / 2);
		g.rotate(radians, (double) w / 2.0, (double) h / 2.0);
		g.drawRenderedImage((RenderedImage) inputImage, null);
		g.dispose();
		return outputImage;
	}

	public static RenderJobHandler getInstance() {
		if (instance == null) {
			instance = new ImageJobRenderer();
		}
		return instance;
	}
}
