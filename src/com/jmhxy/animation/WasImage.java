package com.jmhxy.animation;

import java.io.Serializable;

/**
 * Was 图像格式
 * 
 * @author Langlauf
 * @date
 */
public class WasImage implements Serializable{

	private static final long serialVersionUID = 1L;

	public short[] palette;

	public int spriteCount;

	public int frameCount;

	public int width;

	public int height;

	public int xCenter;

	public int yCenter;

	public WasFrame[][] frames;

	public WasImage() {
		//palette = new short[256];
	}

	public String toString() {
		StringBuffer buf = new StringBuffer();
		buf.append("精灵:\t");
		buf.append(spriteCount);
		buf.append("\r\n");
		buf.append("帧数:\t");
		buf.append(frameCount);
		buf.append("\r\n");
		buf.append("宽度:\t");
		buf.append(width);
		buf.append("\r\n");
		buf.append("高度:\t");
		buf.append(height);
		buf.append("\r\n");
		buf.append("中心X:\t");
		buf.append(xCenter);
		buf.append("\r\n");
		buf.append("中心Y:\t");
		buf.append(yCenter);
		buf.append("\r\n");
		return buf.toString();
	}
}
