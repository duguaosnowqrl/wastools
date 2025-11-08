package com.wildbean.wastools.comp;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import javax.swing.AbstractCellEditor;
import javax.swing.JList;

import com.wildbean.wastools.core.CanvasImage;

public class LayerListCellEditor extends AbstractCellEditor implements ListCellEditor {


	protected LayerCellPanel editorComponent=new LayerCellPanel();
	private CanvasImage image;

	public LayerListCellEditor() {
		editorComponent.setInheritsPopupMenu(true);
		editorComponent.addMouseMotionListener(new MouseMotionListener(){
			public void mouseDragged(MouseEvent e) {
				stopCellEditing();
			}
			public void mouseMoved(MouseEvent e) {
			}
		});
		editorComponent.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				stopCellEditing();
			}
		});
	}

	public Component getListCellEditorComponent(JList list, Object value, int index, boolean isSelected) {
		image=(CanvasImage) value;
		editorComponent.setValue(list,image,index);
		//editorComponent.changeLinkedBase();
		return editorComponent;
	}

	public Object getCellEditorValue() {
		return image;
	}
}
