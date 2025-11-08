package com.jmhxy.animation;

import java.awt.Point;
import java.awt.image.WritableRaster;
import java.io.Serializable;

public class WasFrame implements Serializable {

	private static final long serialVersionUID = 1L;

	public int delay = 1;// 延时帧数

	public int height;

	public int width;

	public int xCenter;// 图像中心点

	public int yCenter;

	/**
	 * 图像原始数据<br>
	 * 0-15位RGB颜色(565)<br>
	 * 16-20为alpha值<br>
	 * pixels[y][x]
	 */
	public int[][] pixels;

	public long endTime;

	/**
	 * 将图像数据画到Image上
	 */
	public void draw(WritableRaster raster, int x, int y) {
		int imageData[] = null;
		int p0, r0, g0, b0;
		double a0;
		int r, g, b, a, index = 0, index0;
		// int numBands = raster.getNumBands();
		try {
			// FIXME out of edge problem
			int minX = raster.getMinX();
			int minY = raster.getMinY();
			int maxX = raster.getWidth();
			int maxY = raster.getHeight();
			int clipWidth = width;
			int clipHeight = height;
			int deltaX = width - clipWidth;
			int deltaY = height - clipHeight;
			if (x < minX) {
				deltaX = minX - x;
				clipWidth -= minX - x;
				x = minX;
			}
			if (y < minY) {
				deltaY = minY - y;
				clipHeight -= minY - y;
				y = minY;
			}
			if (x + clipWidth > maxX)
				clipWidth = maxX - x;
			if (y + clipHeight > maxY)
				clipHeight = maxY - y;
			if (clipWidth <= 0 || clipHeight <= 0)
				return;
			// draw(pixels, raster, deltaX, deltaY, clipWidth, clipHeight);
			imageData = raster.getPixels(x, y, clipWidth, clipHeight, imageData);
			for (int row = deltaY; row < clipHeight + deltaY; row++) {
				for (int c = deltaX; c < clipWidth + deltaX; c++) {
					// r g b a
					index0 = index;
					r = imageData[index++];
					g = imageData[index++];
					b = imageData[index++];
					a = imageData[index++];
					
					p0 = pixels[row][c];
					r0 = ((p0 >>> 11) & 0x1F) << 3;
					g0 = ((p0 >>> 5) & 0x3F) << 2;
					b0 = (p0 & 0x1F) << 3;
					if (a > 0) {
						a0 = (((p0 >>> 16) & 0x1f) << 3) / 255.0;
						r = (int) (r * (1 - a0) + r0 * a0);
						g = (int) (g * (1 - a0) + g0 * a0);
						b = (int) (b * (1 - a0) + b0 * a0);
						a += (0xFF - a) * a0;
						if (a > 0xFF)
							a = 0xFF;
					} else {
						a = ((p0 >>> 16) & 0x1f) << 3;
						r=r0;
						b=b0;
						g=g0;
					}
					imageData[index0++] = r;
					imageData[index0++] = g;
					imageData[index0++] = b;
					imageData[index0] = a;
				}
			}
			raster.setPixels(x, y, clipWidth, clipHeight, imageData);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * 将图像绘到指定raster，对齐到给定的中心点位置
	 * 
	 * @param raster
	 * @param xCenter
	 *            中心点x
	 * @param yCenter
	 *            中心点y
	 */
	public void drawCenter(WritableRaster raster, int xCenter, int yCenter) {
		int xOffset = xCenter - this.xCenter;
		int yOffset = yCenter - this.yCenter;
		int maxWidth=raster.getWidth();
		int maxHeight=raster.getHeight();
//		if(xOffset+width>maxWidth) {
//			
//		}
//		if(yOffset+height>maxHeight) {
//			
//		}
		draw(raster, xOffset, yOffset);
	}

	public void draw(int[][] pixels, WritableRaster raster, int x, int y, int w, int h) {
		int iArray[] = new int[4];
		for (int row = y; row < h + y; row++) {
			for (int col = x; col < w + x; col++) {
				iArray[0] = ((pixels[row][col] >>> 11) & 0x1F) << 3;
				iArray[1] = ((pixels[row][col] >>> 5) & 0x3f) << 2;
				iArray[2] = (pixels[row][col] & 0x1F) << 3;
				iArray[3] = ((pixels[row][col] >>> 16) & 0x1f) << 3;
				raster.setPixel(col + x, row + y, iArray);
			}
		}
	}

	/**
	 * 边缘范围检测
	 * 
	 * @param point
	 * @return
	 */
	public boolean contain(Point point) {
		return point.x >= 0 && point.x <= width && point.y >= 0 && point.y <= height;
	}

	/**
	 * 边缘碰撞检测
	 * 
	 * @param point
	 * @return
	 */
	public boolean hit(Point point) {
		// TODO Auto-generated method stub
		return contain(point);
	}

}
