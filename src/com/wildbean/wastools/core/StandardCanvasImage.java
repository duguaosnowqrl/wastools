package com.wildbean.wastools.core;

import java.awt.Component;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Toolkit;
import java.awt.image.ColorModel;
import java.awt.image.ImageObserver;
import java.awt.image.MemoryImageSource;
import java.awt.image.PixelGrabber;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import javax.swing.Icon;

import com.jmhxy.util.Utils;

public class StandardCanvasImage extends AbstractCanvasImage {

	private static final long serialVersionUID = 1L;

	private transient Image imageData;

	public StandardCanvasImage(Image image, String name) {
		this.imageData = image;
		this.name = name;
	}

	public Icon getIcon() {
		return Utils.loadIcon("standard.png");
	}

	@Override
	public String getInfo() {
		return "标准图片\n宽度\t" + imageData.getWidth(null) + "\n高度\t" + imageData.getHeight(null);
	}

	public void draw(Image bgImage) {
		bgImage.getGraphics().drawImage(imageData, x, y, null);
	}

	public int getHeight() {
		return imageData.getHeight(null);
	}

	public int getWidth() {
		return imageData.getWidth(null);
	}

	@Override
	public CanvasImage clone() {
		StandardCanvasImage newImage = new StandardCanvasImage(imageData, name);
		newImage.setLocation(x, y);
		newImage.setVisible(visible);
		return newImage;
	}

	private void readObject(ObjectInputStream s) throws ClassNotFoundException, IOException {
		s.defaultReadObject();

		int w = s.readInt();
		int h = s.readInt();
		int[] pixels = (int[]) (s.readObject());

		if (pixels != null) {
			Toolkit tk = Toolkit.getDefaultToolkit();
			ColorModel cm = ColorModel.getRGBdefault();
			imageData = tk.createImage(new MemoryImageSource(w, h, cm, pixels, 0, w));
			loadImage(imageData);
		}
	}

	protected final static Component component = new Component() {
		private static final long serialVersionUID = 1L;
	};

	protected final static MediaTracker tracker = new MediaTracker(component);

	static int id;

	/**
	 * Loads the image, returning only when the image is loaded.
	 * 
	 * @param image
	 *            the image
	 */
	protected void loadImage(Image image) {
		synchronized (tracker) {
			id++;
			tracker.addImage(image, id);
			try {
				tracker.waitForID(id, 0);
			} catch (InterruptedException e) {
				System.out.println("INTERRUPTED while loading Image");
			}
			//int loadStatus = tracker.statusID(id, false);
			tracker.removeImage(image, id);
		}
	}

	private void writeObject(ObjectOutputStream s) throws IOException {
		s.defaultWriteObject();

		int w = getWidth();
		int h = getHeight();
		int[] pixels = imageData != null ? new int[w * h] : null;

		if (imageData != null) {
			try {
				PixelGrabber pg = new PixelGrabber(imageData, 0, 0, w, h, pixels, 0, w);
				pg.grabPixels();
				if ((pg.getStatus() & ImageObserver.ABORT) != 0) {
					throw new IOException("failed to load image contents");
				}
			} catch (InterruptedException e) {
				throw new IOException("image load interrupted");
			}
		}

		s.writeInt(w);
		s.writeInt(h);
		s.writeObject(pixels);
	}

	public Image getData() {
		return imageData;
	}

	public void setData(Object imageData) {
		this.imageData=(Image) imageData;
	}
}
