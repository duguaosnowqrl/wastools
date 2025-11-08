package com.wildbean.wastools.core;

import java.awt.Point;
import java.awt.Rectangle;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.Serializable;

public abstract class AbstractCanvasImage implements CanvasImage,Serializable{
	
	private static final long serialVersionUID = 1L;

	protected String name;

	protected boolean visible = true;

	protected int spriteIndex;

	protected int frameIndex;

	protected int x;

	protected int y;

	protected long animTime;

	protected long totalDuration;

	protected CanvasImage linkedBase;

	protected boolean isBase;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
		fireDataChanged();
	}

	public boolean isVisible() {
		return visible;
	}

	public void setVisible(boolean visible) {
		this.visible = visible;
		fireDataChanged();
	}

	public boolean contain(Point p) {
		return p.x >= x && p.x <= x + getWidth() && p.y >= y && p.y <= y + getHeight();
	}

	public void translate(int dx, int dy) {
		x += dx;
		y += dy;
		fireDataChanged();
	}

	public int getSpriteIndex() {
		return spriteIndex;
	}

	public void setSpriteIndex(int index) {
		totalDuration=WasTools.FRAME_INTERVAL*getFrameCount();
		fireDataChanged();
	}

	/**
	 * 以base为基准,精灵中心对齐
	 * 
	 * @param base
	 */
	public void alignToCenter(CanvasImage base) {
		x = base.getX() + base.getWidth() / 2 - getWidth() / 2;
		y = base.getY() + base.getHeight() / 2 - getHeight() / 2;
		fireDataChanged();
	}

	public synchronized void update(long elapsedTime) {}

	@Override
	public String toString() {
		return name;
	}

	public String getInfo() {
		return "Name: "+name+"\nType: "+getType(); 
	}

	public void setLocation(int x, int y) {
		this.x = x;
		this.y = y;
		fireDataChanged();
	}

	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}

	/**
	 * 第index+1 帧
	 * 
	 * @param n
	 */

	public void setFrameIndex(int index) {
		frameIndex=index;
	}

	public int getFrameIndex() {
		return frameIndex;
	}

	public int getFrameCount() {
		return 1;
	}

	public int getTotalDelay() {
		return getFrameCount();
	}

	public boolean isLinked(Object base) {
		return linkedBase == base;
	}

	public void setLinkedBase(CanvasImage image) {
		linkedBase = image;
		fireDataChanged();
	}

	public CanvasImage getLinkedBase() {
		return linkedBase;
	}

	public boolean isLinked() {
		return linkedBase != null;
	}

	public boolean isBase() {
		return isBase;
	}

	public void setBase(boolean isBase) {
		this.isBase = isBase;
		fireDataChanged();
	}

	/**
	 * If any <code>PropertyChangeListeners</code> have been registered, the
	 * <code>changeSupport</code> field describes them.
	 * 
	 * @serial
	 * @since 1.2
	 * @see #addPropertyChangeListener
	 * @see #removePropertyChangeListener
	 * @see #firePropertyChange
	 */
	private PropertyChangeSupport changeSupport;

	/**
	 * menual fire the listeners that the sprite index has changed!
	 * 
	 */
	public void fireSpriteIndexChanged() {
		firePropertyChange(SPRITE_INDEX_CHANGED, null, spriteIndex);
	}

	/**
	 * Support for reporting bound property changes for Object properties. This
	 * method can be called when a bound property has changed and it will send
	 * the appropriate PropertyChangeEvent to any registered
	 * PropertyChangeListeners.
	 * 
	 * @param propertyName
	 *            the property whose value has changed
	 * @param oldValue
	 *            the property's previous value
	 * @param newValue
	 *            the property's new value
	 */
	protected void firePropertyChange(String propertyName, Object oldValue, Object newValue) {
		//PropertyChangeSupport changeSupport = this.changeSupport;
		if (changeSupport == null
				|| (oldValue != null && newValue != null && oldValue.equals(newValue))) {
			return;
		}
		changeSupport.firePropertyChange(propertyName, oldValue, newValue);
	}

	/**
	 * Adds a PropertyChangeListener to the listener list. The listener is
	 * registered for all bound properties of this class, including the
	 * following:
	 * <ul>
	 * <li>this Component's font ("font")</li>
	 * <li>this Component's background color ("background")</li>
	 * <li>this Component's foreground color ("foreground")</li>
	 * <li>this Component's focusability ("focusable")</li>
	 * <li>this Component's focus traversal keys enabled state
	 * ("focusTraversalKeysEnabled")</li>
	 * <li>this Component's Set of FORWARD_TRAVERSAL_KEYS
	 * ("forwardFocusTraversalKeys")</li>
	 * <li>this Component's Set of BACKWARD_TRAVERSAL_KEYS
	 * ("backwardFocusTraversalKeys")</li>
	 * <li>this Component's Set of UP_CYCLE_TRAVERSAL_KEYS
	 * ("upCycleFocusTraversalKeys")</li>
	 * <li>this Component's preferred size ("preferredSize")</li>
	 * <li>this Component's minimum size ("minimumSize")</li>
	 * <li>this Component's maximum size ("maximumSize")</li>
	 * <li>this Component's name ("name")</li>
	 * </ul>
	 * Note that if this <code>Component</code> is inheriting a bound
	 * property, then no event will be fired in response to a change in the
	 * inherited property.
	 * <p>
	 * If <code>listener</code> is <code>null</code>, no exception is
	 * thrown and no action is performed.
	 * 
	 * @param listener
	 *            the property change listener to be added
	 * 
	 * @see #removePropertyChangeListener
	 * @see #getPropertyChangeListeners
	 * @see #addPropertyChangeListener(java.lang.String,
	 *      java.beans.PropertyChangeListener)
	 */
	public synchronized void addPropertyChangeListener(PropertyChangeListener listener) {
		if (listener == null) {
			return;
		}
		if (changeSupport == null) {
			changeSupport = new PropertyChangeSupport(this);
		}
		changeSupport.addPropertyChangeListener(listener);
	}

	/**
	 * Removes a PropertyChangeListener from the listener list. This method
	 * should be used to remove PropertyChangeListeners that were registered for
	 * all bound properties of this class.
	 * <p>
	 * If listener is null, no exception is thrown and no action is performed.
	 * 
	 * @param listener
	 *            the PropertyChangeListener to be removed
	 * 
	 * @see #addPropertyChangeListener
	 * @see #getPropertyChangeListeners
	 * @see #removePropertyChangeListener(java.lang.String,java.beans.PropertyChangeListener)
	 */
	public synchronized void removePropertyChangeListener(PropertyChangeListener listener) {
		if (listener == null || changeSupport == null) {
			return;
		}
		changeSupport.removePropertyChangeListener(listener);
	}

	/**
	 * Returns an array of all the property change listeners registered on this
	 * component.
	 * 
	 * @return all of this component's <code>PropertyChangeListener</code>s
	 *         or an empty array if no property change listeners are currently
	 *         registered
	 * 
	 * @see #addPropertyChangeListener
	 * @see #removePropertyChangeListener
	 * @see #getPropertyChangeListeners(java.lang.String)
	 * @see java.beans.PropertyChangeSupport#getPropertyChangeListeners
	 * @since 1.4
	 */
	public synchronized PropertyChangeListener[] getPropertyChangeListeners() {
		if (changeSupport == null) {
			return new PropertyChangeListener[0];
		}
		return changeSupport.getPropertyChangeListeners();
	}

	/**
	 * Adds a PropertyChangeListener to the listener list for a specific
	 * property. The specified property may be user-defined, or one of the
	 * following:
	 * <ul>
	 * <li>this Component's font ("font")</li>
	 * <li>this Component's background color ("background")</li>
	 * <li>this Component's foreground color ("foreground")</li>
	 * <li>this Component's focusability ("focusable")</li>
	 * <li>this Component's focus traversal keys enabled state
	 * ("focusTraversalKeysEnabled")</li>
	 * <li>this Component's Set of FORWARD_TRAVERSAL_KEYS
	 * ("forwardFocusTraversalKeys")</li>
	 * <li>this Component's Set of BACKWARD_TRAVERSAL_KEYS
	 * ("backwardFocusTraversalKeys")</li>
	 * <li>this Component's Set of UP_CYCLE_TRAVERSAL_KEYS
	 * ("upCycleFocusTraversalKeys")</li>
	 * </ul>
	 * Note that if this <code>Component</code> is inheriting a bound
	 * property, then no event will be fired in response to a change in the
	 * inherited property.
	 * <p>
	 * If <code>propertyName</code> or <code>listener</code> is
	 * <code>null</code>, no exception is thrown and no action is taken.
	 * 
	 * @param propertyName
	 *            one of the property names listed above
	 * @param listener
	 *            the property change listener to be added
	 * 
	 * @see #removePropertyChangeListener(java.lang.String,
	 *      java.beans.PropertyChangeListener)
	 * @see #getPropertyChangeListeners(java.lang.String)
	 * @see #addPropertyChangeListener(java.lang.String,
	 *      java.beans.PropertyChangeListener)
	 */
	public synchronized void addPropertyChangeListener(String propertyName,
			PropertyChangeListener listener) {
		if (listener == null) {
			return;
		}
		if (changeSupport == null) {
			changeSupport = new PropertyChangeSupport(this);
		}
		changeSupport.addPropertyChangeListener(propertyName, listener);
	}

	/**
	 * Removes a <code>PropertyChangeListener</code> from the listener list
	 * for a specific property. This method should be used to remove
	 * <code>PropertyChangeListener</code>s that were registered for a
	 * specific bound property.
	 * <p>
	 * If <code>propertyName</code> or <code>listener</code> is
	 * <code>null</code>, no exception is thrown and no action is taken.
	 * 
	 * @param propertyName
	 *            a valid property name
	 * @param listener
	 *            the PropertyChangeListener to be removed
	 * 
	 * @see #addPropertyChangeListener(java.lang.String,
	 *      java.beans.PropertyChangeListener)
	 * @see #getPropertyChangeListeners(java.lang.String)
	 * @see #removePropertyChangeListener(java.beans.PropertyChangeListener)
	 */
	public synchronized void removePropertyChangeListener(String propertyName,
			PropertyChangeListener listener) {
		if (listener == null || changeSupport == null) {
			return;
		}
		changeSupport.removePropertyChangeListener(propertyName, listener);
	}

	/**
	 * Returns an array of all the listeners which have been associated with the
	 * named property.
	 * 
	 * @return all of the <code>PropertyChangeListener</code>s associated
	 *         with the named property; if no such listeners have been added or
	 *         if <code>propertyName</code> is <code>null</code>, an empty
	 *         array is returned
	 * 
	 * @see #addPropertyChangeListener(java.lang.String,
	 *      java.beans.PropertyChangeListener)
	 * @see #removePropertyChangeListener(java.lang.String,
	 *      java.beans.PropertyChangeListener)
	 * @see #getPropertyChangeListeners
	 * @since 1.4
	 */
	public synchronized PropertyChangeListener[] getPropertyChangeListeners(String propertyName) {
		if (changeSupport == null) {
			return new PropertyChangeListener[0];
		}
		return changeSupport.getPropertyChangeListeners(propertyName);
	}

//	public void setData(Object image) {
//		this.imageData = image;
//		setSpriteIndex(0);
//		fireDataChanged();
//	}

	public void alignToCenter(Rectangle rect) {
		x = rect.x + rect.width / 2 - getWidth() / 2;
		y = rect.y + rect.height / 2 - getHeight() / 2;
		fireDataChanged();
	}

	public int getType() {
		return TYPE_STANDARD;
	}

	public CanvasImage clone(){
		try {
			return (CanvasImage) super.clone();
		} catch (CloneNotSupportedException e) {
			e.printStackTrace();
			return null;
		}
	}
	public int getSpriteCount() {
		return 1;
	}
	public Rectangle getBounds() {
		return new Rectangle(getX(),getY(),getWidth(),getHeight());
	}
	/**
	 * CanvasImage的数据发生变化,Canvas应该监听DATA_CHANGED,设置isDirty为true
	 */
	public void fireDataChanged() {
		firePropertyChange(DATA_CHANGED, null, this);
		//System.out.println("fireImageChanged");
	}
	public String getTypeName() {
		String typename="未知";
		switch (getType()) {
		case TYPE_STANDARD:
			typename="标准图像";
			break;
		case TYPE_SPRITE:
			typename="精灵图像";
			break;
		case TYPE_CHAT_TEXT:
			typename="文本动画";
			break;
		default:
			break;
		}
		return typename;
	}
}
