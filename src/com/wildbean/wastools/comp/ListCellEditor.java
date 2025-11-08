package com.wildbean.wastools.comp;

import java.awt.Component;

import javax.swing.CellEditor;
import javax.swing.JList;

public interface ListCellEditor extends CellEditor {
	public Component getListCellEditorComponent(JList list, Object value, int index, boolean isSelected);
}
