package com.wildbean.wastools.core;

import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;

import javax.swing.Icon;

import com.jmhxy.animation.WasFrame;
import com.jmhxy.animation.WasImage;
import com.jmhxy.util.Utils;

public class SpriteCanvasImage extends AbstractCanvasImage {

	private static final long serialVersionUID = 1L;
	
	private WasImage imageData;

	public SpriteCanvasImage(WasImage image, String name) {
		this.imageData=image;
		this.name=name;
		setSpriteIndex(0);
	}
	
	public WasImage getData() {
		return imageData;
	}
	
	public void alignToCenter(CanvasImage base) {
		if (base.getType()==getType()) {
			SpriteCanvasImage sprite=(SpriteCanvasImage) base;
			x = sprite.x + sprite.imageData.xCenter - imageData.xCenter;
			y = sprite.y + sprite.imageData.yCenter - imageData.yCenter;
			setSpriteIndex(sprite.spriteIndex);
			setFrameIndex(sprite.frameIndex);
			fireSpriteIndexChanged();
		} else {
			alignToCenter(base.getBounds());
		}
		fireDataChanged();
	}

	public void alignToCenter(Rectangle rect) {
		x = rect.x + rect.width / 2 - imageData.xCenter;
		y = rect.y + rect.height / 2 - imageData.yCenter;
		fireDataChanged();
	}

	public void draw(Image bgImage) {
		BufferedImage bufferedImage;
		if (bgImage instanceof BufferedImage) {
			bufferedImage = (BufferedImage) bgImage;
		}else {
			//if the image isn't BufferedImage,create a tmp BufferedImage!
			bufferedImage=new BufferedImage(bgImage.getWidth(null),bgImage.getHeight(null),BufferedImage.TYPE_INT_ARGB);
		}
		WritableRaster raster = bufferedImage.getRaster();
		WasFrame frame = imageData.frames[spriteIndex][frameIndex];
		frame.draw(raster, x + imageData.xCenter - frame.xCenter, y + imageData.yCenter
				- frame.yCenter);
		if(bufferedImage!=bgImage) {
			bgImage.getGraphics().drawImage(bufferedImage, 0, 0, null);
		}
	}

	public int getFrameCount() {
		return imageData.frameCount;
	}

	public int getHeight() {
		return imageData.height;
	}

	public String getInfo() {
		return imageData.toString();
	}

	public int getSpriteCount() {
		return imageData.spriteCount;
	}

	public int getType() {
		return TYPE_SPRITE;
	}

	public void setFrameIndex(int index) {
		if (index >= getFrameCount()) {
			index %= getFrameCount();
		}
		frameIndex = index;
		animTime = imageData.frames[spriteIndex][frameIndex].endTime - 1;
	}

//	public void setImage(Object image) {
//		// TODO Auto-generated method stub
//
//	}

	/**
	 * set the image's sprite index<br>
	 * if need to changed the linked-image's sprite index, use:
	 * 
	 * <pre>
	 * fireSpriteIndexChanged()
	 * </pre>
	 * 
	 * @param index
	 */
	public void setSpriteIndex(int index) {

		if (index >= getSpriteCount()) {
			index %= getSpriteCount();
		}
		this.spriteIndex = index;
		WasFrame[] animation = imageData.frames[index];
		totalDuration = 0;
		for (WasFrame frame : animation) {
			totalDuration += frame.delay * WasTools.FRAME_INTERVAL;
			frame.endTime = totalDuration;
		}
		fireDataChanged();

	}

	public void update(long elapsedTime) {
		if (imageData!=null&&imageData.frameCount > 1) {
			animTime += elapsedTime;
			if (animTime < 0) {
				animTime += totalDuration;
			}
			if (elapsedTime < 0) {
				frameIndex = 0;
			}
			if (animTime >= totalDuration) {
				animTime %= totalDuration;
				frameIndex = 0;
			}
			WasFrame[] frames = imageData.frames[spriteIndex];
			while (animTime > frames[frameIndex].endTime) {
				frameIndex++;
			}
		}

	}

	public Icon getIcon() {
		return Utils.loadIcon("was.png");
	}

	@Override
	public int getTotalDelay() {
		int delay = 0;
		WasFrame[] frames = imageData.frames[spriteIndex];
		for (WasFrame frame : frames) {
			delay += frame.delay;
		}
		return delay;
	}

	@Override
	public CanvasImage clone() {
		SpriteCanvasImage newImage = new SpriteCanvasImage(imageData, name);
		newImage.setLocation(x, y);
		newImage.setVisible(visible);
		newImage.setSpriteIndex(spriteIndex);
		newImage.setFrameIndex(frameIndex);
		return newImage;
	}

	public int getWidth() {
		return imageData.width;
	}

	public void setData(Object imageData) {
		this.imageData = (WasImage) imageData;
	}
}
