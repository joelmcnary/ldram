/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop.ui.util;

import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;

public class VerticalScrollOnlyPanel extends JPanel implements Scrollable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 9214308063549065941L;

	/*
	 * (non-Javadoc)
	 * @see javax.swing.Scrollable#getScrollableTracksViewportHeight()
	 */
	public boolean getScrollableTracksViewportHeight() {
		if (parentScrollPane == null) {
			return false;
		}
		int parentHeight = parentScrollPane.getHeight();
		int thisHeight = this.getPreferredSize().height;
		// Force this to the height of the parent only
		// if this is smaller than the parent.
		return (thisHeight <= parentHeight);
	}

	/*
	 * (non-Javadoc)
	 * @see javax.swing.Scrollable#getScrollableTracksViewportWidth()
	 */
	public boolean getScrollableTracksViewportWidth() {
		return true;
	}

	/*
	 * (non-Javadoc)
	 * @see javax.swing.Scrollable#getPreferredScrollableViewportSize()
	 */
	public Dimension getPreferredScrollableViewportSize() {
		return this.getPreferredSize();
	}

	/*
	 * (non-Javadoc)
	 * @see
	 * javax.swing.Scrollable#getScrollableBlockIncrement(java.awt.Rectangle,
	 * int, int)
	 */
	public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
		return 1;
	}

	/*
	 * (non-Javadoc)
	 * @see javax.swing.Scrollable#getScrollableUnitIncrement(java.awt.Rectangle,
	 * int, int)
	 */
	public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
		return 1;
	}

	private JScrollPane parentScrollPane;

	/**
	 * @return Returns the parentScrollPane.
	 */
	public JScrollPane getParentScrollPane() {
		return parentScrollPane;
	}

	/**
	 * @param parentScrollPane The parentScrollPane to set.
	 */
	public void setParentScrollPane(JScrollPane parentScrollPane) {
		this.parentScrollPane = parentScrollPane;
	}

	/**
	 * 
	 */
	public VerticalScrollOnlyPanel() {
		super();
	}

	/**
	 * @param isDoubleBuffered
	 */
	public VerticalScrollOnlyPanel(boolean isDoubleBuffered) {
		super(isDoubleBuffered);
	}

	/**
	 * @param layout
	 */
	public VerticalScrollOnlyPanel(LayoutManager layout) {
		super(layout);
	}

	/**
	 * @param layout
	 * @param isDoubleBuffered
	 */
	public VerticalScrollOnlyPanel(LayoutManager layout,
			boolean isDoubleBuffered) {
		super(layout, isDoubleBuffered);
	}
}
