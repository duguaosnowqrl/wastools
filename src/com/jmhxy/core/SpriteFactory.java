package com.jmhxy.core;

import java.awt.Image;
import java.awt.Toolkit;
import java.util.TreeMap;

import javax.swing.ImageIcon;

import com.jmhxy.animation.Animation;
import com.jmhxy.animation.Sprite;
import com.jmhxy.encoder.WasDecoder;

/**
 * Sprite 工厂类<br>
 * 
 * @author Langlauf
 * @date
 */
public class SpriteFactory {

	/** <sprite id, sprite instance> */
	private static TreeMap<String, Sprite> sprites = new TreeMap<String, Sprite>();

	public static Sprite loadCursor(String filename) {
		return loadSprite("/Resources/cursor/" + filename);
	}

	public static Image loadMap(String filename) {
		return new ImageIcon(GameMain.class.getResource(filename)).getImage();
	}

	public static Sprite loadSprite(String filename) {
		if (filename == null)
			return null;
		Sprite sprite = sprites.get(filename);
		if (sprite == null) {
			try {
				// WASImage image = new WASImage();
				// image.loadWAS(filename);
				// sprite = new Sprite(image.width, image.height, image.centerX, image.centerY);
				// for (int i = 0; i < image.spriteCount; i++) {
				// Animation anim = new Animation();
				// for (int j = 0; j < image.frameCount; j++) {
				// WASFrame frame = image.frames[i][j];
				// anim.addFrame(frame.getImage(), frame.delay * GameMain.ANIMATION_INTERVAL, frame.x, frame.y);
				// }
				// sprite.addAnimation(anim);
				// }

				WasDecoder decoder = new WasDecoder();
				decoder.load(filename);
				int centerX, centerY;
				centerX = decoder.getCenterX();
				centerY = decoder.getCenterY();
				sprite = new Sprite(decoder.getWidth(), decoder.getHeight(), centerX, centerY);
				int s = decoder.getSpriteCount();
				int f = decoder.getFrameCount();
				for (int i = 0; i < s; i++) {
					Animation anim = new Animation();
					for (int j = 0; j < f; j++) {
						int index = i * f + j;
						anim.addFrame(decoder.getFrame(index), decoder.getDelay(index) * GameMain.ANIMATION_INTERVAL,
							centerX, centerY);
					}
					sprite.addAnimation(anim);
				}
				sprites.put(filename, sprite);
			} catch (Exception e) {
				System.err.println("load was failed:" + filename + ":" + e.getClass());
				e.printStackTrace();
			}
		} else {
			try {
				return sprite.clone();
			} catch (CloneNotSupportedException e) {
				e.printStackTrace();
			}
		}
		return sprite;
	}

	public static Animation loadAnimation(String filename, int index) {
		Sprite s = loadSprite(filename);
		return (s == null) ? null : s.getAnimation(index);
	}

	public static Animation loadAnimation(String filename) {
		return loadAnimation(filename, 0);
	}

	public static Image loadImage(String filename) {
		if (filename.endsWith(".was")) {
			Sprite s = loadSprite(filename);
			return (s == null) ? null : s.getImage();
		} else {
			return Toolkit.getDefaultToolkit().getImage(filename);
		}
	}

	/**
	 * 取得指定ID的动画<br>
	 * 注意:<BR>
	 * 返回的动画是共享的!!
	 * 
	 * @param id
	 * @return
	 */
	public static Animation getAnimationByID(int id) {
		String filename;
		if (id == 0x438BB629)
			filename = "/Resources/fireworks/特效/蓝色妖姬.was";
		else
			filename = "/Resources/fireworks/花卉/玫瑰2.was";
		Sprite sprite = sprites.get(filename);
		if (sprite == null)
			sprite = SpriteFactory.loadSprite(filename);
		return sprite.getAnimation(0);
	}

}
