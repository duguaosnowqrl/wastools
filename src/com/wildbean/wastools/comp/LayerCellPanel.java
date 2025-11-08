package com.wildbean.wastools.comp;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.ListModel;
import javax.swing.UIManager;
import javax.swing.border.Border;

import com.jmhxy.util.Utils;
import com.wildbean.wastools.core.CanvasImage;

public class LayerCellPanel extends JPanel {

	private JList list;

	private static final long serialVersionUID = 1L;

	private static final Icon ICON_VISIBLE = Utils
			.loadIcon("visible.png");

	private static final Icon ICON_LINKED_THIS = Utils
			.loadIcon("linked_current.png");

	private static final Icon ICON_CURRENT = Utils
			.loadIcon("current.png");

	private static final Icon ICON_LINKED = Utils
	.loadIcon("linked.png");

	private static final String CMD_VISIBLE_LINKED = "visible of all linked layers";
	
	private static final String CMD_VISIBLE_NON_LINKED = "visible of all non-linked layers";

	private static final String CMD_VISIBLE_OTHERS = "visible of other layers";

	private JLabel visibleLabel;

	private JLabel linkedLabel;

	private JLabel typeLabel;

	private JLabel nameLabel;

	private Color cellBackground = UIManager.getColor("Panel.background");

	private Color cellForeground = UIManager.getColor("Panel.foreground");

	private Color selectionForeground = UIManager.getColor("List.selectionForeground");

	private Color selectionBackground = UIManager.getColor("List.selectionBackground");

	private Border iconBorder = BorderFactory.createMatteBorder(0, 0, 0, 1, Color.BLUE);

	private Border cellBorder = BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY);

	private CanvasImage image;

	private Dimension iconSize = new Dimension(16, 16);

	private JPopupMenu indexMenu;

	private int index;

	private JPopupMenu visibleMenu;

	public Color getCellForeground() {
		return cellForeground;
	}

	public void setCellForeground(Color cellForeground) {
		this.cellForeground = cellForeground;
	}

	public Color getSelectionBackground() {
		return selectionBackground;
	}

	public void setSelectionBackground(Color selectionBackground) {
		this.selectionBackground = selectionBackground;
	}

	public Color getSelectionForeground() {
		return selectionForeground;
	}

	public void setSelectionForeground(Color selectionForeground) {
		this.selectionForeground = selectionForeground;
	}

	public void setCellBackground(Color cellBackground) {
		this.cellBackground = cellBackground;
	}

	public LayerCellPanel() {
		addMouseListener(eventHandler);
		visibleLabel = new JLabel(ICON_VISIBLE);
		visibleLabel.setBorder(iconBorder);
		visibleLabel.setPreferredSize(iconSize);
		visibleLabel.addMouseListener(eventHandler);
		//visibleLabel.setComponentPopupMenu(getVisibleMenu());
		linkedLabel = new JLabel();
		linkedLabel.setBorder(iconBorder);
		linkedLabel.setPreferredSize(iconSize);
		linkedLabel.addMouseListener(eventHandler);
		typeLabel = new JLabel("",JLabel.LEFT);
		typeLabel.setBorder(iconBorder);
		typeLabel.setForeground(Color.BLUE);
		typeLabel.addMouseListener(eventHandler);
		nameLabel = new JLabel("", JLabel.LEFT);
		nameLabel.addMouseListener(eventHandler);
		GridBagLayout layout = new GridBagLayout();
		layout.rowWeights = new double[] { 0.1 };
		layout.rowHeights = new int[] { 20 };
		layout.columnWeights = new double[] { 0.0, 0.0, 0.0, 0.1 };
		layout.columnWidths = new int[] { 18, 18, 35, 200 };
		this.setLayout(layout);
		this.setBorder(cellBorder);
		this.add(visibleLabel, new GridBagConstraints(0, 0, 1, 1, 0.0, 0.0,
				GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(0, 0, 0, 0),
				0, 0));
		this.add(linkedLabel, new GridBagConstraints(1, 0, 1, 1, 0.0, 0.0,
				GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(0, 0, 0, 0),
				0, 0));
		this.add(typeLabel, new GridBagConstraints(2, 0, 1, 1, 0.0, 0.0, GridBagConstraints.CENTER,
				GridBagConstraints.HORIZONTAL, new Insets(0, 2, 0, 0), 0, 0));
		this.add(nameLabel, new GridBagConstraints(3, 0, 1, 1, 0.1, 0.0, GridBagConstraints.CENTER,
				GridBagConstraints.HORIZONTAL, new Insets(0, 5, 0, 0), 0, 0));
	}

	public void setValue(JList list, CanvasImage image, int index) {
		this.image = image;
		this.list = list;
		this.index = index;
		configure();
	}

	private void configure() {
		nameLabel.setText(image.getName());
		typeLabel.setIcon(image.getIcon());
		typeLabel.setText(String.valueOf(image.getSpriteIndex() + 1));
		visibleLabel.setIcon(image.isVisible() ? ICON_VISIBLE : null);
		linkedLabel.setIcon(image.isLinked(list.getSelectedValue()) ? ICON_LINKED_THIS:(image.isLinked()||image.isBase()?ICON_LINKED : null));
		indexMenu = null;
		if (list.isSelectedIndex(index)) {
			linkedLabel.setIcon(ICON_CURRENT);
			setBackground(getSelectionBackground());
			setForeground(getSelectionForeground());
		} else {
			setBackground(getCellBackground());
			setForeground(getCellForeground());
		}
	}

	public Color getCellBackground() {
		return cellBackground;
	}

	public CanvasImage getValue() {
		return image;
	}

	private JPopupMenu getIndexMenu() {
		if (indexMenu == null) {
			indexMenu = new JPopupMenu();
			int count = image.getSpriteCount();
			for (int i = 0; i < count; i++) {
				JMenuItem item = new JMenuItem(String.valueOf(i + 1));
				item.setActionCommand("sprite" + i);
				item.addActionListener(eventHandler);
				indexMenu.add(item);
			}
		}
		return indexMenu;
	}

	private JPopupMenu getVisibleMenu() {
		if(visibleMenu==null) {
			visibleMenu=new JPopupMenu();
			{
				JMenuItem item=new JMenuItem("显示/隐藏链接的图层");
				item.setActionCommand(CMD_VISIBLE_LINKED);
				item.addActionListener(eventHandler);
				visibleMenu.add(item);
			}
			{
				JMenuItem item=new JMenuItem("显示/隐藏未链接的图层");
				item.setActionCommand(CMD_VISIBLE_NON_LINKED);
				item.addActionListener(eventHandler);
				visibleMenu.add(item);
			}
			{
				JMenuItem item=new JMenuItem("显示/隐藏所有其它图层");
				item.setActionCommand(CMD_VISIBLE_OTHERS);
				item.addActionListener(eventHandler);
				visibleMenu.add(item);
			}
		}
		return visibleMenu;
	}
	
	private class EventHandler implements MouseListener, ActionListener {

		public void mouseClicked(MouseEvent e) {
			Object source = e.getSource();
			if (source == visibleLabel) {
				image.setVisible(!image.isVisible());
			} else if (source == linkedLabel) {
				if (!list.isSelectedIndex(index)) {
					CanvasImage base = (CanvasImage) list.getSelectedValue();
					if (image.getLinkedBase() != base) {
						image.setLinkedBase(base);
						base.setBase(true);
					}else if(base!=null){
						image.setLinkedBase(null);
						base.setBase(isAlignBase(base));
					}else {
						image.setLinkedBase(null);
					}
					replaceLinkedBase(image,null);
				}
			} else if (source == typeLabel) {
				if(image.getSpriteCount()>1)
				getIndexMenu().show(typeLabel, 0, -5 + typeLabel.getY() + typeLabel.getHeight());
				// clear sleection ?
				// getIndexMenu().getSelectionModel().clearSelection();
			} else if (source == nameLabel) {

			}
			configure();
		}

		public void mouseEntered(MouseEvent e) {
		}

		public void mouseExited(MouseEvent e) {
		}

		public void mousePressed(MouseEvent e) {

		}

		public void mouseReleased(MouseEvent e) {
		}

		public void actionPerformed(ActionEvent e) {
			String cmd = e.getActionCommand();
			if (cmd.startsWith("sprite")) {
				int index = Integer.parseInt(cmd.substring(6));
				image.setSpriteIndex(index);
				image.fireSpriteIndexChanged();
			}
		}

	}

	private EventHandler eventHandler = new EventHandler();

	/**
	 * 根据鼠标点击的位置判断是否可以选择这一行
	 * 
	 * @param x
	 * @param y
	 * @return
	 */
	public boolean canSelect(int x, int y) {
		return x >= typeLabel.getX();
	}

	public boolean isAlignBase(CanvasImage base) {
		ListModel model = list.getModel();
		int size = model.getSize();
		for (int i = 0; i < size; i++) {
			CanvasImage img = (CanvasImage) model.getElementAt(i);
			if (img.getLinkedBase() == base) {
				return true;
			}
		}
		return false;
	}

	public void replaceLinkedBase(CanvasImage base,CanvasImage newBase) {
		ListModel model = list.getModel();
		int size = model.getSize();
		for (int i = 0; i < size; i++) {
			CanvasImage img = (CanvasImage) model.getElementAt(i);
			if (img.getLinkedBase() == base) {
				img.setLinkedBase(newBase);
			}
		}
		base.setBase(false);
		if(newBase!=null)
		newBase.setBase(true);
	}
}
