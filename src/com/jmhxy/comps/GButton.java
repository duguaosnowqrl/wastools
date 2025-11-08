package com.jmhxy.comps;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.Action;
import javax.swing.ButtonModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;

import com.jmhxy.animation.Frame;
import com.jmhxy.animation.Sprite;
import com.jmhxy.core.GameMain;

/**
 * 自定义的Button类<br>
 * 使用游戏资源来显示
 * 
 * @author Langlauf
 * @date
 */
public class GButton extends JButton {
	private static final long serialVersionUID = -325670333791283101L;

	/**
	 * 按钮按下时是否自动向右下偏移
	 */
	private boolean autoOffset = false;

	public GButton() {

	}

	public GButton(Action action) {
		super(action);
	}

	/**
	 * 设置一个包括4帧图片的数组作为按钮的4种状态,0-3依次为normal,pressed,rollover,disabled
	 * 
	 * @param frames
	 */
	public GButton(int width, int height, List<Frame> frames) {
		init(width, height, frames);
	}

	public GButton(Sprite sprite) {
		init(sprite);
	}

	public void init(int width, int height, List<Frame> frames) {
		setSize(width, height);
		// changed ui
		setUI(new GButtonUI());
		setFont(GameMain.TEXT_FONT);
		setForeground(Color.WHITE);
		setHorizontalTextPosition(JButton.CENTER);
		setVerticalTextPosition(JButton.CENTER);
		setHorizontalAlignment(JButton.CENTER);
		setVerticalAlignment(JButton.CENTER);
		// changed viewer properties
		setIgnoreRepaint(true);
		setBorder(null);
		// setOpaque(false);
		setFocusable(false);
		setContentAreaFilled(false);
		// set icons
		try {
			setIcon(new ImageIcon(frames.get(0).getFixedImage(width, height)));
			setPressedIcon(new ImageIcon(frames.get(1).getFixedImage(width, height)));
			setRolloverIcon(new ImageIcon(frames.get(2).getFixedImage(width, height)));
			setDisabledIcon(new ImageIcon(frames.get(3).getFixedImage(width, height)));
		} catch (Exception e) {
			// e.printStackTrace();
			if (frames.size() < 3)
				autoOffset = true;
		}
	}

	public void init(Sprite sprite) {
		List<Frame> frames = sprite.getAnimation(0).getFrames();
		int width = sprite.getWidth(), height = sprite.getHeight();
		init(width, height, frames);
	}

	public boolean isAutoOffset() {
		return autoOffset;
	}

	// 碰撞检测
	// public boolean contains(int x, int y) {
	// return super.contains(x, y);
	// }

	/**
	 * 按钮按下时是否自动向右下偏移
	 */
	public void setAutoOffset(boolean autoOffset) {
		this.autoOffset = autoOffset;
	}

}

class GButtonUI extends BasicButtonUI {
	@Override
	protected void paintIcon(Graphics g, JComponent c, Rectangle iconRect) {
		GButton btn = (GButton) c;
		ButtonModel model = btn.getModel();
		if (btn.isAutoOffset() && model.isArmed() && model.isPressed()) {
			defaultTextShiftOffset = 1; // down
		} else {
			defaultTextShiftOffset = 0;
		}
		setTextShiftOffset();
		super.paintIcon(g, c, iconRect);
	}

	protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
		AbstractButton b = (AbstractButton) c;
		ButtonModel model = b.getModel();
		if (model.isArmed() && model.isPressed()) {
			defaultTextShiftOffset = 1; // down
		} else {
			defaultTextShiftOffset = 0;
		}
		setTextShiftOffset();
		super.paintText(g, c, textRect, text);
	}
}
