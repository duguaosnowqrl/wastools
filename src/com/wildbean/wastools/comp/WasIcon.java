package com.wildbean.wastools.comp;

import java.awt.Component;
import java.awt.Graphics;

import javax.swing.Icon;

import com.jmhxy.animation.Animation;


public class WasIcon implements Icon {
	
	private int width;
	
	private int height;

	private Animation animation;
	
	public WasIcon(Animation animation) {
		this.animation=animation;
		this.width=animation.getWidth();
		this.height=animation.getHeight();
	}

	public int getIconHeight() {
		return height;
	}

	public int getIconWidth() {
		return width;
	}

	public void paintIcon(Component c, Graphics  g, int x, int y) {
		//FIXME animation update!!!
		animation.update(100);
		g.clearRect(0, 0, width, height);
		g.drawImage(animation.getImage(), x, y, c);
	}

}
