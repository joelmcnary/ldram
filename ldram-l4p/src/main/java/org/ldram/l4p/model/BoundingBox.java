/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.model;

import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationMatrix;

public class BoundingBox {

	private double minX = Double.POSITIVE_INFINITY;
	private double minY = Double.POSITIVE_INFINITY;
	private double minZ = Double.POSITIVE_INFINITY;
	private double maxX = Double.NEGATIVE_INFINITY;
	private double maxY = Double.NEGATIVE_INFINITY;
	private double maxZ = Double.NEGATIVE_INFINITY;

	public BoundingBox() {
	}

	public BoundingBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
		this.minX = minX;
		this.minY = minY;
		this.minZ = minZ;
		this.maxX = maxX;
		this.maxY = maxY;
		this.maxZ = maxZ;
	}

	public BoundingBox(BoundingBox other) {
		if (other != null && !other.isEmpty()) {
			this.minX = other.minX;
			this.minY = other.minY;
			this.minZ = other.minZ;
			this.maxX = other.maxX;
			this.maxY = other.maxY;
			this.maxZ = other.maxZ;
		}
	}

	public boolean isEmpty() {
		return minX > maxX || minY > maxY || minZ > maxZ;
	}

	public void expand(double x, double y, double z) {
		if (x < minX) {
			minX = x;
		}
		if (y < minY) {
			minY = y;
		}
		if (z < minZ) {
			minZ = z;
		}
		if (x > maxX) {
			maxX = x;
		}
		if (y > maxY) {
			maxY = y;
		}
		if (z > maxZ) {
			maxZ = z;
		}
	}

	public void expand(ThreeDPoint point) {
		if (point != null) {
			expand(point.getX(), point.getY(), point.getZ());
		}
	}

	public void expand(BoundingBox other) {
		if (other == null || other.isEmpty()) {
			return;
		}
		expand(other.minX, other.minY, other.minZ);
		expand(other.maxX, other.maxY, other.maxZ);
	}

	public void expandTransformed(BoundingBox childBox, TransformationMatrix matrix) {
		if (childBox == null || childBox.isEmpty()) {
			return;
		}
		for (ThreeDPoint corner : childBox.getCorners()) {
			expand(matrix == null ? corner : matrix.transform(corner));
		}
	}

	public BoundingBox transformed(TransformationMatrix matrix) {
		BoundingBox result = new BoundingBox();
		result.expandTransformed(this, matrix);
		return result;
	}

	public ThreeDPoint[] getCorners() {
		if (isEmpty()) {
			return new ThreeDPoint[0];
		}
		return new ThreeDPoint[] { new ThreeDPoint(minX, minY, minZ), new ThreeDPoint(maxX, minY, minZ),
					new ThreeDPoint(minX, maxY, minZ), new ThreeDPoint(maxX, maxY, minZ),
					new ThreeDPoint(minX, minY, maxZ), new ThreeDPoint(maxX, minY, maxZ),
					new ThreeDPoint(minX, maxY, maxZ), new ThreeDPoint(maxX, maxY, maxZ) };
	}

	public ThreeDPoint getMin() {
		return isEmpty() ? new ThreeDPoint(0, 0, 0) : new ThreeDPoint(minX, minY, minZ);
	}

	public ThreeDPoint getMax() {
		return isEmpty() ? new ThreeDPoint(0, 0, 0) : new ThreeDPoint(maxX, maxY, maxZ);
	}

	public ThreeDPoint getCenter() {
		if (isEmpty()) {
			return new ThreeDPoint(0, 0, 0);
		}
		return new ThreeDPoint((minX + maxX) / 2.0, (minY + maxY) / 2.0, (minZ + maxZ) / 2.0);
	}

	public ThreeDPoint getSize() {
		if (isEmpty()) {
			return new ThreeDPoint(0, 0, 0);
		}
		return new ThreeDPoint(maxX - minX, maxY - minY, maxZ - minZ);
	}

}
