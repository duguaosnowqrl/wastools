package com.jmhxy.animation;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.Serializable;
import java.util.Vector;

public class Sprite implements Serializable {
	private static final long serialVersionUID = 3020344223229541682L;

	public static final int ANGLE_BOTTOM_RIGHT = 0x0;

	public static final int ANGLE_BOTTOM_LEFT = 0x1;

	public static final int ANGLE_TOP_LEFT = 0x2;

	public static final int ANGLE_TOP_RIGHT = 0x3;

	public static final int ANGLE_BOTTOM = 0x4;

	public static final int ANGLE_LEFT = 0x5;

	public static final int ANGLE_TOP = 0x6;

	public static final int ANGLE_RIGHT = 0x7;

	private Vector<Animation> animations;

	int angle;// 当前是第几个动画（哪个方向）

	Animation currAnimation;

	int x;// 中心点的屏幕偏移位置

	int y;

	int width;// 大小

	int height;

	int centerX;// 中心点

	int centerY;

	float dx;// 速度

	float dy;

	float acceX;// 加速度

	float acceY;

	private boolean visible = true;

	public Sprite(int width, int height, int centerX, int centerY) {
		animations = new Vector<Animation>();
		this.width = width;
		this.height = height;
		this.centerX = centerX;
		this.centerY = centerY;
	}

	public static Sprite newInstance(Sprite sprite) {
		Sprite newSprite = new Sprite(sprite.width, sprite.height, sprite.centerX, sprite.centerY);
		for (Animation anim : sprite.animations) {
			newSprite.animations.add(new Animation(anim));
		}
		newSprite.reset();
		return newSprite;
	}

	public void reset() {
		angle = 0;
		currAnimation = animations.get(0);
	}

	public void update(long elapsedTime) {
		// update animation
		dx += acceX * elapsedTime;
		dy += acceY * elapsedTime;
		if (dx != 0 || dy != 0) {
			x += 0.5 + dx * elapsedTime;
			y += 0.5 + dy * elapsedTime;
		}
		currAnimation.update(elapsedTime);
	}

	public void addAnimation(Animation anim) {
		anim.reset();
		animations.add(anim);
		currAnimation = animations.get(0);
	}

	public int getAngle() {
		return angle;
	}

	public void setAngle(int index) {
		//FIXME angle
		if (index >=animations.size())
			index -= 4;
		this.angle = index;
		boolean canPlay = currAnimation.canPlay;
		currAnimation = animations.get(angle);
		currAnimation.canPlay = canPlay;
	}

	public synchronized void draw(Graphics g) {
		if (visible) {
			int x1 = x - currAnimation.getCenterX();
			int y1 = y - currAnimation.getCenterY();
			// int x1 = x + (centerX - currAnimation.getCenterX());
			// int y1 = y + (centerY - currAnimation.getCenterY());
			g.drawImage(currAnimation.getImage(), x1, y1, null);
		}
	}

	public float getAcceX() {
		return acceX;
	}

	public float getAcceY() {
		return acceY;
	}

	public void setAcceY(float acceY) {
		this.acceY = acceY;
	}

	public void setAcceX(float acceX) {
		this.acceX = acceX;
	}

	public int getX() {
		return x;
	}

	public void setX(int x) {
		this.x = x;
	}

	public int getY() {
		return y;
	}

	public void setY(int y) {
		this.y = y;
	}

	public float getVelocityX() {
		return dx;
	}

	public void setVelocityX(float dx) {
		this.dx = dx;
	}

	public float getVelocityY() {
		return dy;
	}

	public void setVelocityY(float dy) {
		this.dy = dy;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public void setLocation(Point point) {
		x = point.x;
		y = point.y;
	}

	public Point getLocation() {
		return new Point(x, y);
	}

	/**
	 * 精灵移动到游戏坐标[x,y]
	 * 
	 * @param x
	 * @param y
	 */
	public void move(int x, int y) {

	}

	/**
	 * 是否到达目的点
	 * 
	 * @return
	 */
	public boolean isArrived() {
		return false;
	}

	public boolean canPlay() {
		return currAnimation.canPlay;
	}

	public int getRepeat() {
		return currAnimation.repeat;
	}

	public void setRepeat(int repeat) {
		currAnimation.repeat = repeat;
		currAnimation.canPlay = true;
		visible = true;
	}

	public Animation getAnimation(int index) {
		return animations.get(index);
	}

	public void setVisible(boolean b) {
		visible = b;
	}

	public Image getImage() {
		return currAnimation.getImage();
	}

	/**
	 * 计算目标点相对中心点的角度
	 * 
	 * @param src
	 * @param mouse
	 * @return 8个方向之一
	 */
	public static int computeAngle(Point src, Point mouse) {
		double dy, dx, k;
		int angle = Sprite.ANGLE_BOTTOM_RIGHT;
		dy = mouse.y - src.y;
		dx = mouse.x - src.x;
		if (dx == 0) {
			return (dy >= 0) ? Sprite.ANGLE_BOTTOM : Sprite.ANGLE_TOP;
		} else if (dy == 0) { return (dx >= 0) ? Sprite.ANGLE_RIGHT : Sprite.ANGLE_LEFT; }
		k = Math.abs(dy / dx);
		if (k >= k2) {
			if (dy > 0)
				angle = Sprite.ANGLE_BOTTOM;
			else
				angle = Sprite.ANGLE_TOP;
		} else if (k <= k1) {
			if (dx > 0)
				angle = Sprite.ANGLE_RIGHT;
			else
				angle = Sprite.ANGLE_LEFT;
		} else if (dy > 0) {
			if (dx > 0)
				angle = Sprite.ANGLE_BOTTOM_RIGHT;
			else
				angle = Sprite.ANGLE_BOTTOM_LEFT;
		} else {
			if (dx > 0)
				angle = Sprite.ANGLE_TOP_RIGHT;
			else
				angle = Sprite.ANGLE_TOP_LEFT;
		}
		return angle;
	}

	private static double k1 = Math.tan(Math.PI / 8);

	private static double k2 = 3 * k1;

	public boolean contains(Point p) {
		Rectangle rect = new Rectangle(x - centerX, y - centerY, width, height);
		return rect.contains(p);
	}

	public Sprite clone() throws CloneNotSupportedException {
		Sprite newSprite = new Sprite(width, height, centerX, centerY);
		newSprite.animations = new Vector<Animation>(animations.size());
		for (Animation anim : animations) {
			newSprite.animations.add(anim.clone());
		}
		newSprite.reset();
		return newSprite;
	}

}
