package com.jmhxy.animation;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.Serializable;

public class Frame implements Serializable{
	private static final long serialVersionUID = -7750015391484154342L;
	Image image;
	long endTime;
	int centerX;
	int centerY;
	public int width;
	public int height;
	public Frame(Image image,long endTime,int centerX,int centerY) {
		this.image=image;
		this.endTime=endTime;
		this.centerX=centerX;
		this.centerY=centerY;
		width=image.getWidth(null);
		height=image.getHeight(null);
	}
	public Image getImage() {
		return image;
	}
	public Image getFixedImage(int width,int height) {
		BufferedImage buf=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
		Graphics g = buf.getGraphics();
		g.drawImage(image, -centerX, -centerY, null);
		g.dispose();
		return buf;
	}
}
