package com.wildbean.wastools.core;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;

public class Canvas extends JPanel {
	private static final long serialVersionUID = 1L;

	public static final String LAYER_SELECTED = "LayerSelected";

	public static final String UPDATE_PREFERENCES = "RefreshViewport";

	transient BufferedImage bufImg;

	public transient CanvasImage curImage;

	private Color canvasBackground;

	protected int canvasWidth;

	protected int canvasHeight;

	private transient boolean playing = true;

	private transient UpdateThread updateThread = new UpdateThread();

	private class UpdateThread extends Thread {
		public void run() {
			lastTime = System.currentTimeMillis();
			while (!bStop) {
				try {
				    if (!export&&bUpdate && bufImg != null) {
				        updateAnimations();
				        paintCanvas();
				        repaint();
				    }
					Thread.sleep(50);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
	};

	private transient Graphics2D bufGraphics;

	private Vector<CanvasImage> images;

	private transient Point srcPoint;

	private transient boolean bStop;

	private transient boolean bUpdate = true;

	private class EventHandler implements ActionListener, PropertyChangeListener, KeyListener,
			MouseInputListener {
		Vector<Integer> keyList = new Vector<Integer>();

		private final Integer KEY_LEFT = new Integer(KeyEvent.VK_LEFT);

		private final Integer KEY_UP = new Integer(KeyEvent.VK_UP);

		private final Integer KEY_RIGHT = new Integer(KeyEvent.VK_RIGHT);

		private final Integer KEY_DOWN = new Integer(KeyEvent.VK_DOWN);

		public void actionPerformed(ActionEvent e) {

		}

		public void mousePressed(MouseEvent e) {
			requestFocus(true);
			if (e.getButton() == MouseEvent.BUTTON1) {
				srcPoint = e.getPoint();
				if (autoSelect) {
					int size = images.size();
					for (int i = 0; i < size; i++) {
						CanvasImage image = images.get(i);
						if (image.isVisible() && image.contain(e.getPoint())) {
							firePropertyChange(LAYER_SELECTED, null, image);
							setCurrentImage(image);
							break;
						}
					}
				}
				setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
			}
		}

		public void mouseReleased(MouseEvent e) {
			srcPoint = null;// cursor
			setCursor(Cursor.getDefaultCursor());
		}

		public void mouseDragged(MouseEvent e) {
			// move all selected sprite
			if (srcPoint == null)
				return;
			setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
			Point curPoint = e.getPoint();
			int dx = curPoint.x - srcPoint.x;
			int dy = curPoint.y - srcPoint.y;
			if (curImage != null) {
				curImage.translate(dx, dy);
				for (CanvasImage image : images) {
					if (image.getLinkedBase() == curImage) {
						image.translate(dx, dy);
					}
				}
			}
			srcPoint = curPoint;
		}

		public void keyPressed(KeyEvent e) {
			int key = e.getKeyCode();
			if (key == KeyEvent.VK_LEFT) {// left
				if (keyList.contains(KEY_UP)) {// left+up
					curImage.setSpriteIndex(2);
				} else if (keyList.contains(KEY_DOWN)) {// left+down
					curImage.setSpriteIndex(1);
				} else {
					curImage.setSpriteIndex(5);
				}
			} else if (key == KeyEvent.VK_UP) {
				if (keyList.contains(KEY_LEFT)) {// left+up
					curImage.setSpriteIndex(2);
				} else if (keyList.contains(KEY_RIGHT)) {// up+right
					curImage.setSpriteIndex(3);
				} else {
					curImage.setSpriteIndex(6);
				}
			} else if (key == KeyEvent.VK_RIGHT) {
				if (keyList.contains(KEY_UP)) {// right+up
					curImage.setSpriteIndex(3);
				} else if (keyList.contains(KEY_DOWN)) {// right+down
					curImage.setSpriteIndex(0);
				} else {
					curImage.setSpriteIndex(7);
				}
			} else if (key == KeyEvent.VK_DOWN) {
				if (keyList.contains(KEY_LEFT)) {// down+left
					curImage.setSpriteIndex(1);
				} else if (keyList.contains(KEY_RIGHT)) {// down+right
					curImage.setSpriteIndex(0);
				} else {
					curImage.setSpriteIndex(4);
				}
			}
			if (curImage != null)
				curImage.fireSpriteIndexChanged();
			if (!keyList.contains(key))// avoid auto-repeat
				keyList.add(key);
		}

		public void keyReleased(KeyEvent e) {
			Integer key = null;
			switch (e.getKeyCode()) {
			case KeyEvent.VK_LEFT:
				key = KEY_LEFT;
				break;
			case KeyEvent.VK_UP:
				key = KEY_UP;
				break;
			case KeyEvent.VK_RIGHT:
				key = KEY_RIGHT;
				break;
			case KeyEvent.VK_DOWN:
				key = KEY_DOWN;
				break;
			}
			keyList.remove(key);
		}

		public void propertyChange(PropertyChangeEvent evt) {
			String cmd = evt.getPropertyName();
			Object source = evt.getSource();
			if (CanvasImage.SPRITE_INDEX_CHANGED.equals(cmd)) {
				CanvasImage destImage = (CanvasImage) source;
				if (destImage != null) {
					int index = (Integer) evt.getNewValue();
					if (index > destImage.getSpriteCount()) {
						destImage.setSpriteIndex(index % destImage.getSpriteCount());
					} else {
						destImage.setSpriteIndex(index);
					}
					for (CanvasImage image : images) {
						if (image.getLinkedBase() == destImage) {
							if (index > image.getSpriteCount()) {
								image.setSpriteIndex(index % image.getSpriteCount());
							} else {
								image.setSpriteIndex(index);
							}
						}
					}
					setDirty(true);
					fireCanvasDataChanged();
				}
			} else if (CanvasImage.DATA_CHANGED.equals(cmd)) {
				setDirty(true);
				fireCanvasDataChanged();
			}
		}

		public void keyTyped(KeyEvent e) {
		}

		public void mouseClicked(MouseEvent e) {
		}

		public void mouseEntered(MouseEvent e) {
		}

		public void mouseExited(MouseEvent e) {
		}

		public void mouseMoved(MouseEvent e) {
		}

	}

	private transient EventHandler eventHandler = new EventHandler();

	private transient boolean autoSelect = false;

	private boolean autoZoom;

	private transient long lastTime;

	/** the canvas is transparent or not? */
	private boolean transparent = true;

	private String canvasName;

	/** 是否为导出过程,如果是导出PNG则要透明背景 */
	private transient boolean export;

	private transient boolean showBoundary;

	private transient String filename;

	private transient boolean isDirty;

	private static final Color GRID_BACKGROUND = new Color(204, 204, 204);

	public static final String CANVAS_DATA_CHANGED = "canvas data has changed";

	public static final int ALIGN_SPRITE = 0;

	public static final int ALIGN_LEFT = 1;

	public static final int ALIGN_HOR_CENTER = 2;

	public static final int ALIGN_RIGHT = 3;

	public static final int ALIGN_TOP = 4;

	public static final int ALIGN_VER_CENTER = 5;

	public static final int ALIGN_BOTTOM = 6;

	public static final String CANVAS_FRAME_INDEX = "canvas frame index";

	public boolean isTransparent() {
		return transparent;
	}

	/**
	 * 替换链接图层的基准
	 * 
	 * @param base
	 * @param newBase
	 */
	public void replaceLinkedBase(CanvasImage base, CanvasImage newBase) {
		int size = images.size();
		for (int i = 0; i < size; i++) {
			CanvasImage img = images.get(i);
			if (img.getLinkedBase() == base) {
				img.setLinkedBase(newBase);
			}
		}
		base.setBase(false);
		if (newBase != null)
			newBase.setBase(true);
	}

	/**
	 * notify the listeners to update data from canvas
	 * 
	 */
	protected void fireCanvasDataChanged() {
		firePropertyChange(CANVAS_DATA_CHANGED, null, null);
		// System.out.println("fireCanvasDataChanged");
	}

	public void setTransparent(boolean transparent) {
		if (this.transparent != transparent) {
			this.transparent = transparent;
			setDirty(true);
		}
	}

	public Canvas() {
		this.images = new Vector<CanvasImage>();
		canvasBackground = Color.BLACK;
		init();
	}

	public Canvas(int width, int height) {
		this.images = new Vector<CanvasImage>();
		canvasBackground = Color.BLACK;
		setCanvasSize(width, height, true);
		init();
		setDirty(true);
	}

	public Canvas(CanvasImage image) {
		this(image.getWidth(), image.getHeight());
		addImage(image);
		setCanvasName(image.getName());
	}

	/**
	 * 绘制画布的背景
	 * 
	 */
	private void paintBackground() {
		if (transparent) {
			if (export) {
				bufGraphics.setComposite(AlphaComposite.Clear);
				bufGraphics.fillRect(0, 0, bufImg.getWidth(), bufImg.getHeight());
			} else {
				bufGraphics.setComposite(AlphaComposite.SrcOver);
				bufGraphics.setColor(Color.WHITE);
				bufGraphics.fillRect(0, 0, bufImg.getWidth(), bufImg.getHeight());
				bufGraphics.setColor(GRID_BACKGROUND);
				int row = (bufImg.getHeight() + 7) / 8;
				int col = (bufImg.getWidth() + 7) / 8;
				int dx = 8, dy = 0;
				for (int r = 0; r < row; r++) {
					dx = (r % 2) * 8;
					for (int c = 0; c < col; c += 2) {
						bufGraphics.fillRect(dx, dy, 8, 8);
						dx += 16;
					}
					dy += 8;
				}
			}
		} else {
			bufGraphics.setComposite(AlphaComposite.SrcOver);
			bufGraphics.setColor(canvasBackground);
			bufGraphics.fillRect(0, 0, bufImg.getWidth(), bufImg.getHeight());
		}
	}

	/**
	 * 此函数必须为同步!!!否则导出图像时,由于多个线程调用此函数,而造成图像不完整!!
	 *
	 */
	public synchronized void paintCanvas() {
		paintBackground();
		for (int i = images.size() - 1; i >= 0; i--) {
			// reverse the order
			CanvasImage image = images.get(i);
			paintImage(image);
		}
		// draw current image's boundary
		if (!export && showBoundary && curImage != null) {
			bufGraphics.setColor(Color.RED);
			bufGraphics.drawRect(curImage.getX(), curImage.getY(), curImage.getWidth() - 1,
					curImage.getHeight() - 1);
		}
	}

	/**
	 * update all animations on the canvas
	 * 
	 */
	public void updateAnimations() {
		int oldIndex=getFrameIndex();
		long currTime = System.currentTimeMillis();
		long elapsedTime = currTime - lastTime;
		if (playing) {
			for (CanvasImage image : images) {
				image.update(elapsedTime);
			}
		}
		lastTime = currTime;
		fireFrameIndexChanged(oldIndex);
	}

	private void init() {
		addKeyListener(eventHandler);
		addMouseListener(eventHandler);
		addMouseMotionListener(eventHandler);
		addPropertyChangeListener(eventHandler);

		updateThread.setDaemon(true);
		updateThread.start();
		setFocusable(true);
		setRequestFocusEnabled(true);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if (bufImg != null) {
			Rectangle rect = getVisibleRect();
			int x = rect.x;
			int y = rect.y;
			int w = rect.width;
			int h = rect.height;
			double rate = Math.max(1.0 * canvasWidth / w, 1.0 * canvasHeight / h);
			if (autoZoom && rate > 1) {
				int cw = (int) (canvasWidth / rate);
				int ch = (int) (canvasHeight / rate);
				x = (w - cw) / 2;
				y = (h - ch) / 2;
				g.drawImage(bufImg, x, y, cw, ch, this);
			} else {
				g.drawImage(bufImg, 0, 0, this);
			}
		}
	}

	public void paintImage(CanvasImage image) {
		// FIXME align center
		// if (picture.bReady) {
		if (image.isVisible())
			image.draw(bufImg);
		// }
	}

	public void setCanvasSize(int width, int height) {
		setCanvasSize(width, height, false);
	}

	public void setCanvasSize(int width, int height, boolean preferredsize) {
		if (preferredsize)
			setPreferredSize(new Dimension(width, height));
		canvasWidth = width;
		canvasHeight = height;
		// 用32位ARGB表示16位RGB+alpha
		if (bufGraphics != null)
			bufGraphics.dispose();
		bufImg = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		bufGraphics = bufImg.createGraphics();
		setDirty(true);
	}

	public void setCanvasBackground(Color background) {
		canvasBackground = background;
		setDirty(true);
	}

	public Color getCanvasBackground() {
		return canvasBackground;
	}

	public void removeImage(CanvasImage image) {
		if (image != null) {
			images.remove(image);
			if (curImage == image) {
				curImage = null;
			}
			image.removePropertyChangeListener(eventHandler);
		}
	}

	public void removeAllImages() {
		for (CanvasImage image : images) {
			image.removePropertyChangeListener(eventHandler);
		}
		images.removeAllElements();
		curImage = null;
	}

	public int getCanvasWidth() {
		return canvasWidth;
	}

	public int getCanvasHeight() {
		return canvasHeight;
	}

	/**
	 * 释放画布
	 * 
	 */
	public void dispose() {
		bStop = true;
		// updateThread.stop();
		bUpdate = false;
		bufGraphics.dispose();
		bufImg = null;
		curImage = null;
		images = null;
		System.gc();
	}

	public void setUpdate(boolean b) {
		bUpdate = b;
	}

	public Dimension getCanvasSize() {
		return new Dimension(canvasWidth, canvasHeight);
	}

	/**
	 * 是否自动缩放
	 * 
	 * @param autoZoom
	 */
	public void setAutoZoom(boolean autoZoom) {
		this.autoZoom = autoZoom;
	}

	public boolean isAutoZoom() {
		return autoZoom;
	}

	/**
	 * 添加图层到最前面,并自动居中摆放<br>
	 * 若不需要自动居中,调用addImage(index,image,false);
	 * 
	 * @see #addImage(int, CanvasImage, boolean)
	 * @param canvasImage
	 */
	public void addImage(CanvasImage canvasImage) {
		addImage(0, canvasImage, true);
	}

	/**
	 * 画布播放最小周期的帧数
	 * 
	 * @return
	 */
	public int getMinFrameCount() {
		// TODO Auto-generated method stub
		int count = 0;
		for (CanvasImage image : images) {
			if (image.isVisible()) {
				count = Math.max(count, image.getFrameCount());
			}
		}
		return count;
	}

	public boolean isAutoSelect() {
		return autoSelect;
	}

	public void setAutoSelect(boolean autoSelect) {
		this.autoSelect = autoSelect;
	}

	public void setCanvasName(String text) {
		canvasName = text;
	}

	public String getCanvasName() {
		return canvasName;
	}

	public void setExport(boolean b) {
		export = b;
	}

	public void firstFrame() {
		pause();
		int oldIndex=getFrameIndex();
		for (CanvasImage image : images) {
			image.setFrameIndex(0);
		}
		fireFrameIndexChanged(oldIndex);
	}

	public void nextFrame() {
		pause();
		int oldIndex=getFrameIndex();
		for (CanvasImage image : images) {
			image.update(WasTools.FRAME_INTERVAL);
		}
		fireFrameIndexChanged(oldIndex);
	}

	/**
	 * 画布显示的帧发生变化
	 * 
	 */
	protected void fireFrameIndexChanged(int oldIndex) {
		firePropertyChange(CANVAS_FRAME_INDEX, oldIndex, getFrameIndex());
	}

	public void prevFrame() {
		pause();
		int oldIndex=getFrameIndex();
		for (CanvasImage image : images) {
			image.update(-WasTools.FRAME_INTERVAL);
		}
		fireFrameIndexChanged(oldIndex);
	}

	public void play() {
		playing = true;
	}

	public void pause() {
		playing = false;
	}

	public boolean isPlaying() {
		return playing;
	}

	public int getTotalDelay() {
		int count = 0;
		for (CanvasImage image : images) {
			if (image.isVisible()) {
				count = Math.max(count, image.getTotalDelay());
			}
		}
		return count;
	}

	public Vector<CanvasImage> getImages() {
		return images;
	}

	/**
	 * 对齐当前图层和链接的图层
	 * 
	 * @param type
	 */
	public void alignImages(int type) {
		int destX = curImage.getX();
		int destY = curImage.getY();
		int width = curImage.getWidth();
		int height = curImage.getHeight();
		if (curImage.isBase()) {
			switch (type) {
			case ALIGN_SPRITE:
				for (CanvasImage image : images) {
					if (image.getLinkedBase() == curImage) {
						image.alignToCenter(curImage);
					}
				}
				break;
			case ALIGN_LEFT:
				for (CanvasImage image : images) {
					if (image.getLinkedBase() == curImage) {
						image.setLocation(destX, image.getY());
					}
				}
				break;
			case ALIGN_HOR_CENTER:
				for (CanvasImage image : images) {
					if (image.getLinkedBase() == curImage) {
						image.setLocation(destX + (width - image.getWidth()) / 2, image.getY());
					}
				}
				break;
			case ALIGN_RIGHT:
				for (CanvasImage image : images) {
					if (image.getLinkedBase() == curImage) {
						image.setLocation(destX + width - image.getWidth(), image.getY());
					}
				}
				break;
			case ALIGN_TOP:
				for (CanvasImage image : images) {
					if (image.getLinkedBase() == curImage) {
						image.setLocation(image.getX(), destY);
					}
				}
				break;
			case ALIGN_VER_CENTER:
				for (CanvasImage image : images) {
					if (image.getLinkedBase() == curImage) {
						image.setLocation(image.getX(), destY + (height - image.getHeight()) / 2);
					}
				}
				break;
			case ALIGN_BOTTOM:
				for (CanvasImage image : images) {
					if (image.getLinkedBase() == curImage) {
						image.setLocation(image.getX(), destY + height - image.getHeight());
					}
				}
				break;
			default:
				break;
			}
		} else {// non-linked ,align base on canvas
			switch (type) {
			case ALIGN_SPRITE:
				curImage.alignToCenter(new Rectangle(0, 0, getWidth(), getHeight()));
				break;
			case ALIGN_LEFT:
				curImage.setLocation(0, destY);
				break;
			case ALIGN_HOR_CENTER:
				curImage.setLocation((getWidth() - width) / 2, destY);
				break;
			case ALIGN_RIGHT:
				curImage.setLocation(getWidth() - width, destY);
				break;
			case ALIGN_TOP:
				curImage.setLocation(destX, 0);
				break;
			case ALIGN_VER_CENTER:
				curImage.setLocation(destX, (getHeight() - height) / 2);
				break;
			case ALIGN_BOTTOM:
				curImage.setLocation(destX, getHeight() - height);
				break;
			default:
				break;
			}
		}

	}

	/**
	 * 是否显示定界框
	 * 
	 * @return
	 */
	public boolean isShowBoundary() {
		return showBoundary;
	}

	public void setShowBoundary(boolean showBoundary) {
		this.showBoundary = showBoundary;
	}

	/**
	 * 设置image为当前图层,并修改链接的关联
	 * 
	 * @param image
	 */
	public void setCurrentImage(CanvasImage image) {
		curImage = image;
		CanvasImage base = curImage.getLinkedBase();
		if (base != null) {
			replaceLinkedBase(base, curImage);
			base.setLinkedBase(curImage);
			curImage.setLinkedBase(null);
		}
		fireFrameIndexChanged(-1);
	}

	public String toString() {
		return canvasName;
	}

	public int indexOfImage(CanvasImage image) {
		return images.indexOf(image);
	}

	/**
	 * 添加图层到画布
	 * 
	 * @param index
	 *            图层顺序,0 - 最前(上)面,-1 - 最后(下)面
	 * @param image
	 * @param autoAlign
	 *            是否自动居中,若为true则重新居中排列,原来的位置信息无效
	 * @see #addImage(CanvasImage)
	 */
	public void addImage(int index, CanvasImage image, boolean autoAlign) {
		if (index == -1) {
			index = images.size();
		}
		if (autoAlign) {
			int x = (canvasWidth - image.getWidth()) / 2;
			int y = (canvasHeight - image.getHeight()) / 2;
			image.setLocation(x, y);
		}
		image.addPropertyChangeListener(eventHandler);
		images.add(index, image);
		setDirty(true);
	}

	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
		canvasName = new File(filename).getName();
	}

	public void save() {
		save(filename);
	}

	public boolean isDirty() {
		return isDirty;
	}

	public void save(String filename) {
		if (filename != null) {
			File file = new File(filename);
			save(file);
		}
	}

	public void setFilename(File file) {
		filename = (file != null) ? file.getAbsolutePath() : null;
		canvasName = file.getName();
	}

	public void setDirty(boolean isDirty) {
		this.isDirty = isDirty;
	}

	public void save(File file) {
		try {
			if (isDirty()) {
				if (!file.exists())
					file.createNewFile();
				ObjectOutputStream objOut = new ObjectOutputStream(new FileOutputStream(file));
				objOut.writeUnshared(this);
				objOut.close();
				setFilename(file);
				setDirty(false);
				fireCanvasDataChanged();
			}
		} catch (Exception e) {
			System.err.println("保存失败:" + e.getMessage());
			e.printStackTrace();
		}
	}

	public static Canvas loadFromFile(String filename) {
		return loadFromFile(new File(filename));
	}

	public static Canvas loadFromFile(File file) {
		Canvas canvas = new Canvas();
		canvas.load(file);
		return canvas;
	}

	public void load(File file) {
		try {
			ObjectInputStream objInput = new ObjectInputStream(new FileInputStream(file));
			Canvas srcCanvas = (Canvas) objInput.readUnshared();
			srcCanvas.stop();
			setCanvasName(srcCanvas.canvasName);
			setCanvasBackground(srcCanvas.canvasBackground);
			setCanvasSize(srcCanvas.canvasWidth, srcCanvas.canvasHeight, true);
			for (CanvasImage image : srcCanvas.images) {
				addImage(-1, image, false);
			}
			setTransparent(srcCanvas.transparent);
			setFilename(file);
			setDirty(false);
			objInput.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void stop() {
		bStop = true;
		if (updateThread != null) {
			updateThread.interrupt();
			// updateThread.stop();
		}
		bUpdate = false;
		if (bufGraphics != null)
			bufGraphics.dispose();
		bufImg = null;
		curImage = null;
	}

	public void load(String filename) {
		load(new File(filename));
	}

	/**
	 * start from 1 to frameCount
	 * 
	 * @return
	 */
	public int getFrameIndex() {
		return curImage != null ? curImage.getFrameIndex() + 1 : -1;
	}

	public void firePreferencesChange() {
		firePropertyChange(Canvas.UPDATE_PREFERENCES, null, getCanvasSize());
	}
}
