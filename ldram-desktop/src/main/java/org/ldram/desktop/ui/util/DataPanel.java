/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop.ui.util;

public interface DataPanel<T> {

	public boolean readDataFromWidgets(T userData);

	public T getData();

	public void setData(T userData);
}
