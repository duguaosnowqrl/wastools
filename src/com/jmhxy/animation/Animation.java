package com.jmhxy.animation;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import java.io.Serializable;
import java.util.Vector;

public class Animation implements Serializable {

	private static final long serialVersionUID = -6869119010889158767L;

	private Vector<Frame> frames;

	int repeat = -1;// 播放次数，-1表示循环

	int index;// 当前动画序号

	Frame currFrame;// 当前帧

	private long animTime;// 动画已播放时间(1周期内)

	private long totalDuration;// 总共持续时间

	boolean canPlay = true;

	/** 动画ID,标识不同的动画 */
	private int id;

	private BufferedImage biSrc;

	private BufferedImage biDest;

	public int getId() {
		return id;
	}

	public Animation() {
		frames = new Vector<Frame>();
	}

	public Animation(Animation anim) {
		totalDuration = anim.totalDuration;
		frames = anim.frames;
		currFrame = anim.currFrame;
	}

	public synchronized void addFrame(Frame frame) {//FIXME totalDuration
		frames.add(frame);
		totalDuration += frame.endTime;
		currFrame = frame;
	}

	public synchronized void addFrame(Image image, long duration, int centerX, int centerY) {
		totalDuration += duration;
		Frame frame = new Frame(image, totalDuration, centerX, centerY);
		frames.add(frame);
		currFrame = frame;
	}

	public synchronized void update(long elapsedTime) {
		// update the image
		if (!canPlay)
			return;
		if (frames.size() > 1) {
			animTime += elapsedTime;
			if (animTime >= totalDuration) {
				animTime %= totalDuration;
				index = 0;
				currFrame = frames.get(0);
				if (repeat > 0) {
					repeat--;
				} else if (repeat == 0) {
					canPlay = false;
					return;
				}
			}
			if(elapsedTime<0)index=0;
			while (animTime > frames.get(index).endTime) {
				index++;
			}
			currFrame = frames.get(index);
		} else if (frames.size() > 0) {
			currFrame = frames.get(0);
		} else {
			currFrame = null;
		}
	}

	/**
	 * 从第0帧开始计算，更新到playTime时间后的帧
	 * 
	 * @param playTime
	 */
	public void updateToTime(long playTime) {
		if (frames.size() > 1) {
			animTime = playTime;
			if (animTime >= totalDuration) {
				animTime %= totalDuration;
				index = 0;
				currFrame = frames.get(0);
				if (repeat > 0) {
					repeat--;
				} else if (repeat == 0) {
					canPlay = false;
					return;
				}
			}
			index=0;
			while (animTime > frames.get(index).endTime) {
				index++;
			}
			currFrame = frames.get(index);
		} else if (frames.size() > 0) {
			currFrame = frames.get(0);
		} else {
			currFrame = null;
		}
	}

	public synchronized Image getImage() {
		if (frames.size() == 0 || !canPlay) {
			return null;
		} else {
			return currFrame.image;
		}
	}

	/**
	 * 从头开始播放这个动画
	 * 
	 */
	public synchronized void reset() {
		animTime = 0;
		index = 0;
		currFrame = frames.get(0);
	}

	public int getWidth() {
		return (currFrame == null) ? 0 : currFrame.width;
	}

	public int getHeight() {
		return (currFrame == null) ? 0 : currFrame.height;
	}

	public int getCenterX() {
		return (currFrame == null) ? 0 : currFrame.centerX;
	}

	public int getCenterY() {
		return (currFrame == null) ? 0 : currFrame.centerY;
	}

	public boolean canPlay() {
		return canPlay;
	}

	public int getRepeat() {
		return repeat;
	}

	public void setRepeat(int repeat) {
		this.repeat = repeat;
		canPlay = true;
	}

	public Vector<Frame> getFrames() {
		return frames;
	}

	public Animation clone() {
		return new Animation(this);
	}

	/**
	 * 生成加亮的图像<br>
	 * !!严重耗时
	 * 
	 * @return
	 */
	public Image getBrightenImage() {
		if (biSrc == null) {
			biSrc = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
			Graphics2D g2=biSrc.createGraphics();
			g2.drawImage(currFrame.image, 0, 0, null);
		}
		if (biDest == null)
			biDest = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
		float scaleFactor = 1.8f;
		float offset = 0f;
		RescaleOp rescale = new RescaleOp(scaleFactor, offset, null);
		rescale.filter(biSrc.getRaster(), biDest.getRaster());

		return biDest;
	}
	
	public int getFrameCount() {
		return frames.size();
	}
}
