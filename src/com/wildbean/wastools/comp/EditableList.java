package com.wildbean.wastools.comp;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Vector;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.ListModel;
import javax.swing.event.CellEditorListener;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.MouseInputListener;

public class EditableList extends JList {
	private static final long serialVersionUID = 1L;

	private ListCellEditor cellEditor;

	protected Component editorComp;

	private int editingIndex;

	private DefaultListModel model;

	private Object lastSelectedItem;

	private class EventHandler implements MouseInputListener, FocusListener, KeyListener,
			CellEditorListener, ListSelectionListener {

		public void mouseClicked(MouseEvent e) {
		}

		public void mouseEntered(MouseEvent e) {
		}

		public void mouseExited(MouseEvent e) {
		}

		public void mousePressed(MouseEvent e) {
			if (isEditing()) {
				stopEditing();
			}
			if (canSelectRow(e.getPoint())) {
				// int index = locationToIndex(e.getPoint());
				// lastSelectedItem = model.get(index);
				lastSelectedItem = getSelectedValue();
			} else {
				setSelectedValue(lastSelectedItem, false);
			}
		}

		public void mouseReleased(MouseEvent e) {
			int index = locationToIndex(e.getPoint());
			if (index != -1 && cellEditor != null) {
				Rectangle rect = getCellBounds(index, index);
				if (e.getY() > rect.y + rect.height)
					return;
				setSelectedValue(lastSelectedItem, false);
				editorComp = cellEditor.getListCellEditorComponent(EditableList.this, model
						.getElementAt(index), index, isSelectedIndex(index));
				// whether the item is selected !!!
				editorComp.setBounds(rect);
				add(editorComp);
				editorComp.validate();
				editingIndex = index;
				int x, y;
				x = e.getX() - rect.x;
				y = e.getY() - rect.y;
				Component source = editorComp.getComponentAt(x, y);
				if (source != editorComp && source != null) {
					x -= source.getX();
					y -= source.getY();
				}
				editorComp.dispatchEvent(new MouseEvent(source, MouseEvent.MOUSE_CLICKED, e
						.getWhen(), e.getModifiers(), x, y, e.getClickCount(), e.isPopupTrigger(),
						e.getButton()));
				editorComp.repaint();
			}
			setSelectedValue(lastSelectedItem, false);
		}

		public void focusGained(FocusEvent e) {
			if (isEditing())
				cancelEditing();
		}

		public void focusLost(FocusEvent e) {
			if (isEditing())
				cancelEditing();
		}

		public void keyPressed(KeyEvent e) {
			int keyCode = e.getKeyCode();
			if (keyCode == KeyEvent.VK_ESCAPE) {
				if (isEditing())
					cancelEditing();
			} else if (keyCode == KeyEvent.VK_ENTER) {
				if (isEditing())
					stopEditing();
			}
		}

		public void keyReleased(KeyEvent e) {
		}

		public void keyTyped(KeyEvent e) {
		}

		public void mouseDragged(MouseEvent e) {
			if (isEditing())
				stopEditing();
		}

		public void mouseMoved(MouseEvent e) {
		}

		public void editingCanceled(ChangeEvent e) {
			cancelEditing();
		}

		public void editingStopped(ChangeEvent e) {
			stopEditing();
		}

		public void valueChanged(ListSelectionEvent e) {
			Object selectedValue = getSelectedValue();
			if (selectedValue != null && lastSelectedItem != selectedValue
					&& (lastSelectedItem == null || !model.contains(lastSelectedItem))) {
				lastSelectedItem = selectedValue;
			}
		}

	}

	private EventHandler eventHandler = new EventHandler();

	public EditableList(DefaultListModel dataModel) {
		super(dataModel);
		this.model = dataModel;
		addMouseListener(eventHandler);
		addFocusListener(eventHandler);
		addKeyListener(eventHandler);
		addListSelectionListener(eventHandler);
	}

	@Override
	public void setModel(ListModel model) {
		super.setModel(model);
		this.model = (DefaultListModel) model;
	}

	public boolean canSelectRow(Point point) {
		int index = locationToIndex(point);
		if (index != -1 && cellEditor != null) {
			Rectangle rect = getCellBounds(index, index);
			if (point.y > rect.y + rect.height)
				return false;
			LayerCellPanel editorComp = (LayerCellPanel) getCellRenderer()
					.getListCellRendererComponent(EditableList.this, model.getElementAt(index),
							index, isSelectedIndex(index), true);
			editorComp.setBounds(rect);
			editorComp.doLayout();
			return editorComp.canSelect(point.x - rect.x, point.y - rect.y);
		}
		return false;
	}

	public void cancelEditing() {
		remove(editorComp);
		editingIndex = -1;
	}

	public void stopEditing() {
		if (editingIndex != -1) {
			Object value = cellEditor.getCellEditorValue();
			model.setElementAt(value, editingIndex);
		}
		remove(editorComp);
		editingIndex = -1;
	}

	public boolean isEditing() {
		return editorComp != null;
	}

	public void setCellEditor(ListCellEditor cellEditor) {
		this.cellEditor = cellEditor;
		this.cellEditor.addCellEditorListener(eventHandler);
	}

	public ListCellEditor getCellEditor() {
		return cellEditor;
	}

	public Object getLastSelectedItem() {
		return lastSelectedItem;
	}

	public void setLastSelectedItem(Object lastSelectedItem) {
		this.lastSelectedItem = lastSelectedItem;
	}
	// @Override
	// public void setSelectedValue(Object anObject, boolean shouldScroll) {
	// super.setSelectedValue(anObject, shouldScroll);
	// lastSelectedItem=anObject;
	// }
}
