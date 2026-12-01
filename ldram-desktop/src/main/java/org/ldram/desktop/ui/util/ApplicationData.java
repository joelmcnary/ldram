/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop.ui.util;

import java.util.UUID;

import javax.swing.JComponent;
import javax.swing.undo.UndoManager;

public class ApplicationData {

	protected UndoManager undoManager;
	protected UUID rootPaneIdentifier;
	protected double relativeFontSize = 1.0;
	protected java.util.List<RefreshListener> refreshListenerList = new java.util.ArrayList<RefreshListener>();
	protected ApplicationSizer sizer;
	protected JComponent masterFrameComponent;

	public void addRefreshListener(RefreshListener listener) {
		this.refreshListenerList.add(listener);
	}

	public void removeRefreshListener(RefreshListener listener) {
		this.refreshListenerList.remove(listener);
	}

	public void dispatchRefreshEvent(String type) {
		RefreshEvent event = new RefreshEvent(type);
		for (RefreshListener listener : refreshListenerList) {
			listener.handleRefreshEvent(event);
		}
	}

	public UndoManager getUndoManager() {
		return undoManager;
	}

	public UUID getRootPaneIdentifier() {
		return rootPaneIdentifier;
	}

	public double getRelativeFontSize() {
		return relativeFontSize;
	}

	public void setUndoManager(UndoManager undoManager) {
		this.undoManager = undoManager;
		return;
	}

	public void setRootPaneIdentifier(UUID rootPaneIdentifier) {
		this.rootPaneIdentifier = rootPaneIdentifier;
		return;
	}

	public void setRelativeFontSize(double relativeFontSize) {
		this.relativeFontSize = relativeFontSize;
		return;
	}

	public ApplicationSizer getApplicationSizer() {
		return this.sizer;
	}

	public void setApplicationSizer(ApplicationSizer sizer) {
		this.sizer = sizer;
	}

	public JComponent getMasterFrameComponent() {
		return masterFrameComponent;
	}

	public void setMasterFrameComponent(JComponent masterFrameComponent) {
		this.masterFrameComponent = masterFrameComponent;
	}
}
