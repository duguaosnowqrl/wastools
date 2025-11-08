package com.wildbean.wastools.core;

import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.beans.PropertyChangeListener;

import javax.swing.Icon;

import com.jmhxy.animation.WasImage;

/**
 * 画布使用的图像格式接口
 * 
 * @author kylixs
 * 
 */
public interface CanvasImage extends Cloneable {

	/**
	 * Canvas应该监听此属性,修改其它链接的图层,还要设置isDirty为true
	 */
	String SPRITE_INDEX_CHANGED = "sprite index changed";
	/**
	 * CanvasImage的数据发生变化,Canvas应该监听DATA_CHANGED,设置isDirty为true
	 */
	String DATA_CHANGED = "image data changed";
	
	int TYPE_STANDARD=0;
	
	int TYPE_SPRITE=1;
	 
	int TYPE_CHAT_TEXT=2;

	void draw(Image bgImage);

	void update(long elapsedTime);

	/**
	 * 仅设置Sprite Index,如果需要通知Canvas更新其它链接的图层改变Index,调用fireSpriteIndexChanged
	 * @param index
	 */
	void setSpriteIndex(int index);

	void setFrameIndex(int index);

	void setData(Object imageData);

	int getX();

	int getY();

	int getWidth();

	int getHeight();

	String getName();

	String getInfo();

	int getType();

	int getSpriteCount();

	int getSpriteIndex();

	int getFrameCount();

	int getFrameIndex();

	boolean isVisible();

	void setVisible(boolean b);

	void setName(String text);

	boolean contain(Point point);

	void translate(int dx, int dy);

	public CanvasImage clone();

	CanvasImage getLinkedBase();

	void setLinkedBase(CanvasImage newBase);

	void setBase(boolean b);

	void removePropertyChangeListener(PropertyChangeListener handler);

	void setLocation(int x, int y);

	void addPropertyChangeListener(PropertyChangeListener handler);
	
	void fireDataChanged();

	boolean isBase();

	void alignToCenter(CanvasImage curImage);

	void alignToCenter(Rectangle rect);

	void fireSpriteIndexChanged();

	int getTotalDelay();

	Object getData();

	Icon getIcon();

	boolean isLinked();

	boolean isLinked(Object object);

	Rectangle getBounds();

	String getTypeName();
}
