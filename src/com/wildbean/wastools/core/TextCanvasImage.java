package com.wildbean.wastools.core;

import java.awt.Image;

import javax.swing.Icon;

import com.jmhxy.comps.ChatFloatPanel;
import com.jmhxy.util.Utils;

public class TextCanvasImage extends AbstractCanvasImage {

	private static final long serialVersionUID = -7438090164278729921L;
	private ChatFloatPanel imageData;

	public TextCanvasImage(ChatFloatPanel chat) {
		imageData = chat;
		setName(getText());
	}

	public TextCanvasImage(String text) {
		this(new ChatFloatPanel(text));
	}

	public void draw(Image bgImage) {
		imageData.paint(bgImage.getGraphics().create(x, y, getWidth(), getHeight()));
	}

	public int getHeight() {
		return imageData.getHeight();
	}

	public Icon getIcon() {
		return Utils.loadIcon("text.png");
	}

	public int getWidth() {
		return imageData.getWidth();
	}

	@Override
	public int getType() {
		return TYPE_CHAT_TEXT;
	}

	@Override
	public void update(long elapsedTime) {
		imageData.update(elapsedTime);
		frameIndex=imageData.getFameIndex();
	}

	@Override
	public int getFrameCount() {
		return imageData.getFrameCount();
	}

	public void setText(String text) {
		imageData.setText(text);
		setName(text);
		fireDataChanged();
	}

	public String getText() {
		return imageData.getText();
	}

	@Override
	public void setFrameIndex(int index) {
		long totalTime = (index + 1) * WasTools.FRAME_INTERVAL-1;
		imageData.updateToTime(totalTime);
		frameIndex=index;
	}

	@Override
	public CanvasImage clone() {
		TextCanvasImage newImage = new TextCanvasImage(getText());
		newImage.setLocation(x, y);
		newImage.setVisible(visible);
		newImage.setName(name);
		newImage.setFrameIndex(getFrameIndex());
		return newImage;
	}

	@Override
	public String getInfo() {
		return "文本:\n" + getText();
	}

	public String getData() {
		return imageData.getText();
	}

	public void setData(Object imageData) {
		String text=(String) imageData;
		this.imageData.setText(text);
	}
}
