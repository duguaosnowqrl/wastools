package com.jmhxy.comps;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;

import javax.swing.JPanel;

/**
 * 游戏对话框类
 * 
 * @author Langlauf
 * @date
 */
public class GDialog extends JPanel {
	private static final long serialVersionUID = 3207034027692111969L;

	private ArrayList<BGImage> bgImages = new ArrayList<BGImage>();

	private boolean closable;

	private MouseListener dialogMouseListener = new MouseAdapter() {
		public void mousePressed(MouseEvent e) {
			if (e.getButton() == MouseEvent.BUTTON1) {
				oldPoint = e.getPoint();
				GDialog dlg = GDialog.this;
				dlg.getParent().setComponentZOrder(dlg, 0);// 移到最上层
			} else if (e.getButton() == MouseEvent.BUTTON3) {// 右击关闭
				if (closable) {
					Container p = GDialog.this.getParent();
					p.remove(GDialog.this);
				}
			}
		}

		public void mouseReleased(MouseEvent e) {
			oldPoint = null;
		}
	};

	private MouseMotionListener dialogMouseMotionListener = new MouseMotionAdapter() {
		public void mouseDragged(MouseEvent e) {// 移动面板
			if (oldPoint != null && movable) {
				Point location = GDialog.this.getLocation();
				location.translate(e.getX() - oldPoint.x, e.getY() - oldPoint.y);
				GDialog.this.setLocation(location);
			}
		}
	};

	private boolean movable;

	private Point oldPoint;

	public GDialog(int width, int height) {
		this(width, height, true, true);
	}

	/**
	 * 
	 * @param bgImage
	 *            背景图片
	 * @param closable
	 *            是否可以关闭
	 * @param movable
	 *            是否可以移动
	 */
	public GDialog(int width, int height, boolean closable, boolean movable) {
		this.closable = closable;
		this.movable = movable;
		// changed viewer properties
		setIgnoreRepaint(true);
		setBorder(null);
		setLayout(null);
		// setOpaque(false);
		setFocusable(false);
		setPreferredSize(new Dimension(width, height));
		setSize(width, height);
		addMouseListener(dialogMouseListener);
		addMouseMotionListener(dialogMouseMotionListener);
	}

	public void addBGImage(Image image, int x, int y) {
		addBGImage(image, x, y, image.getWidth(null), image.getHeight(null));
	}

	public void addBGImage(Image image, int x, int y, int width, int height) {
		bgImages.add(new BGImage(image, x, y, width, height));
	}

	/**
	 * 遍历查找指定名字的子控件
	 * 
	 * @param name
	 * @return
	 */
	public Component getComponentByName(String name) {
		if (name != null) {
			Component[] comps = getComponents();
			for (Component comp : comps) {
				if (name.equals(comp.getName()))
					return comp;
			}
		}
		return null;
	}

	public void paint(Graphics g) {
		for (BGImage bgImage : bgImages) {
			g.drawImage(bgImage.image, bgImage.x, bgImage.y, bgImage.x + bgImage.width, bgImage.y + bgImage.height, 0,
				0, bgImage.width, bgImage.height, null);
		}
		Component[] comps = getComponents();
		for (Component c : comps) {
			Graphics g2 = g.create(c.getX(), c.getY(), c.getWidth(), c.getHeight());
			c.paint(g2);
			g2.dispose();
		}
	}

	public void setClosable(Boolean b) {
		closable = b;
	}

	public void setMovable(Boolean b) {
		movable = b;
	}
}
