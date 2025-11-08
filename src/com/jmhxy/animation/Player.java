package com.jmhxy.animation;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.io.Serializable;
import java.util.HashMap;

import com.jmhxy.comps.ChatFloatPanel;
import com.jmhxy.core.GameMain;
import com.jmhxy.core.SpriteFactory;

public class Player  implements Serializable{

	private static final long serialVersionUID = 1L;

	public static final float NORMAL_SPEED = 0.1f;

	public static final int STATE_MOVING = 0X1;

	public static final int STATE_NORMAL = 0X0;

	private Sprite character;

	private Sprite weapon;

	private Sprite shadow;

	/**
	 * 不同状态对应的人物动画
	 */
	HashMap<Integer, Sprite> characters;

	/**
	 * 不同状态对应的武器动画
	 */
	HashMap<Integer, Sprite> weapons;

	private String name;

	private int state;

	private int x;

	private int y;

	private int angle;

	private Color nameForeground;

	private Color nameBackground;

	private ChatFloatPanel chatPanel;

	private String chatText;

	private Font nameFont;

	public Player(String name) {
		this.name = name;
		characters = new HashMap<Integer, Sprite>();
		weapons = new HashMap<Integer, Sprite>();
		shadow = SpriteFactory.loadSprite("/Resources/character/shadow.was");
		nameFont = GameMain.TEXT_NAME_FONT;
		nameForeground = GameMain.TEXT_NAME_COLOR;
		nameBackground = GameMain.TEXT_NAME_BGCOLOR;
		chatPanel = new ChatFloatPanel();
	}

	public void changeAngle(Point mouse) {
		Point center = character.getLocation();
		int angle = Sprite.computeAngle(center, mouse);
		setAngle(angle);
	}

	public boolean contains(Point p) {
		boolean b = character.contains(p) || shadow.contains(p);
		if (weapon != null && !b)
			b = weapon.contains(p);
		return b;
	}

	public void draw(Graphics g) {
		shadow.draw(g);
		character.draw(g);
		if (weapon != null)
			weapon.draw(g);
		g.setFont(nameFont);
		int textY = character.getY() + 30;
		int textX = character.x - g.getFontMetrics().stringWidth(name) / 2;
		Graphics2D g2d = (Graphics2D) g.create();
		g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2d.setColor(nameBackground);
		g2d.drawString(name, textX + 1, textY + 1);
		g2d.setColor(nameForeground);
		g2d.drawString(name, textX, textY);
		g2d.dispose();

		if (chatText != null && chatText.length() > 0) {
			int chatX = x - chatPanel.getWidth() / 2;
			int chatY = y - character.centerY - 10 - chatPanel.getHeight();
			Graphics g2 = g.create(chatX, chatY, chatPanel.getWidth(), chatPanel.getHeight());
			chatPanel.paint(g2);
			g2.dispose();
		}
	}

	public Point getLocation() {
		return character.getLocation();
	}

	public String getName() {
		return name;
	}

	public String getChatText() {
		return chatText;
	}

	public void setChatText(String chatText) {
		this.chatText = chatText;
		chatPanel.setText(chatText);
	}

	public void move() {
		setState(Player.STATE_MOVING);
		setAngle(angle);
		switch (angle) {
		case Sprite.ANGLE_RIGHT:
			setVelocityX(NORMAL_SPEED);
			setVelocityY(0);
			break;
		case Sprite.ANGLE_BOTTOM:
			setVelocityX(0);
			setVelocityY(NORMAL_SPEED);
			break;
		case Sprite.ANGLE_LEFT:
			setVelocityX(-NORMAL_SPEED);
			setVelocityY(0);
			break;
		case Sprite.ANGLE_TOP:
			setVelocityX(0);
			setVelocityY(-NORMAL_SPEED);
			break;
		case Sprite.ANGLE_BOTTOM_RIGHT:
			setVelocityX(NORMAL_SPEED);
			setVelocityY(NORMAL_SPEED);
			break;
		case Sprite.ANGLE_BOTTOM_LEFT:
			setVelocityX(-NORMAL_SPEED);
			setVelocityY(NORMAL_SPEED);
			break;
		case Sprite.ANGLE_TOP_RIGHT:
			setVelocityX(NORMAL_SPEED);
			setVelocityY(-NORMAL_SPEED);
			break;
		case Sprite.ANGLE_TOP_LEFT:
			setVelocityX(-NORMAL_SPEED);
			setVelocityY(-NORMAL_SPEED);
			break;
		}
	}

	/**
	 * 增加一个状态的character和weapon
	 * 
	 * @param state
	 * @param character
	 * @param weapon
	 */
	public void put(int state, Sprite character, Sprite weapon) {
		if (character == null)
			throw new IllegalArgumentException("character cann't be null!");
		characters.put(state, character);
		weapons.put(state, weapon);
	}

	public void finish() {
		character = characters.get(STATE_NORMAL);
		weapon = weapons.get(STATE_NORMAL);
	}

	public void setAngle(int angle) {
		this.angle = angle;
		character.setAngle(angle);
		if (weapon != null) {
			weapon.setAngle(angle);
		}
	}

	public void setLocation(Point location) {
		setLocation(location.x, location.y);
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setState(int state) {
		if (state < characters.size()) {
			this.state = state;
			character = characters.get(state);
			weapon = weapons.get(state);
		}
	}

	public int getState() {
		return state;
	}

	public void setVelocityX(float dx) {
		character.setVelocityX(dx);
	}

	public void setVelocityY(float dy) {
		character.setVelocityY(dy);
	}

	public void stop() {
		setState(Player.STATE_NORMAL);
		setVelocityX(0);
		setVelocityY(0);
	}

	public void update(long elapsedTime) {
		character.x = x;
		character.y = y;
		shadow.update(elapsedTime);
		character.update(elapsedTime);
		shadow.x = character.x;
		shadow.y = character.y;
		if (weapon != null) {
			weapon.update(elapsedTime);
			weapon.x = character.x;
			weapon.y = character.y;
		}
		x = character.x;
		y = character.y;
	}

	public boolean isMoving() {
		return state == STATE_MOVING;
	}

	public Color getNameBackground() {
		return nameBackground;
	}

	public void setNameBackground(Color textBackground) {
		this.nameBackground = textBackground;
	}

	public Color getNameForeground() {
		return nameForeground;
	}

	public void setNameForeground(Color textForeground) {
		this.nameForeground = textForeground;
	}

	public int getAngle() {
		return angle;
	}

	public void setLocation(int x, int y) {
		this.x = x;
		this.y = y;
	}

	// public void setMotion(int index) {
	//		
	// }
}
