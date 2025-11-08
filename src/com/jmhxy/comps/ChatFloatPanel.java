package com.jmhxy.comps;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import javax.swing.JPanel;

public class ChatFloatPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private transient GFormattedLabel label;
	
	private String text;

	public ChatFloatPanel(String text) {
		this.text=text;
		init();
	}
	
	private void init() {
		setBorder(null);
		setLayout(null);
		setOpaque(false);
		setIgnoreRepaint(true);
		setFocusable(false);
		label = new GFormattedLabel(text);
		add(label);
		label.setLocation(4, 2);
		setText(text);
	}

	public ChatFloatPanel() {
		this(null);
	}

	@Override
	public void paint(Graphics g) {
		Graphics2D g2d = (Graphics2D) g.create();
		g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
		g2d.setColor(Color.BLACK);
		g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
		g2d.dispose();
		Component[] comps = getComponents();
		for (Component c : comps) {
			Graphics g2 = g.create(c.getX(), c.getY(), c.getWidth(), c.getHeight());
			c.paint(g2);
			g2.dispose();
		}
	}

	public void setText(String chatText) {
		this.text=chatText;
		label.setFormattedText(chatText);
		Dimension d = label.computeSize(14*7);
		label.setSize(d);
		Dimension size=new Dimension(8+d.width,6+d.height);
		setSize(size);
		setPreferredSize(size);
	}

	public String getText() {
		return text;
	}

	public int getFrameCount() {
		return label.getFrameCount();
	}

	public void update(long elapsedTime) {
		label.update(elapsedTime);
	}

	public void updateToTime(long totalTime) {
		label.updateToTime(totalTime);
	}
	private void readObject(ObjectInputStream s) throws IOException {
		try {
			text=(String) s.readObject();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
			text="#17加载失败,读取不到文字";
		}
		init();
	}

	private void writeObject(ObjectOutputStream s) throws IOException {
		s.writeObject(text);
	}

	public int getFameIndex() {
		return label.getFrameIndex();
	}
	
}
