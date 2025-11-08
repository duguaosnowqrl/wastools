package com.jmhxy.comps;

import java.awt.Image;

/**
 * 面板的背景图片类
 * 
 * @author Langlauf
 * @date
 */
public class BGImage {
	public Image image;

	public int x;

	public int y;

	public int width;

	public boolean visible;

	public int height;

	public BGImage(Image image, int x, int y, int width, int height) {
		this.image = image;
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		visible = true;
	}

}
