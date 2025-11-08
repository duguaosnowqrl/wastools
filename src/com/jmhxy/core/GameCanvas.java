package com.jmhxy.core;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.Vector;

import javax.swing.JPanel;

import com.jmhxy.animation.Fireworks;
import com.jmhxy.animation.Player;
import com.jmhxy.animation.Sprite;
import com.jmhxy.comps.NullRepaintManager;

//DONE 添加动画的播放次数，如使用技能动画（只播放１次），鼠标点击地面效果

public class GameCanvas extends JPanel {

	private static final long serialVersionUID = -5324089420192935553L;

	/**
	 * 背景图片(地图)
	 */
	Image bgImage;

	Sprite clickAnim;// 鼠标指针点击

	Sprite cursor;// 鼠标指针动画

	BufferedImage offscreenImage;

	Graphics offsreenGraphics;

	long lastTime;

	Player player;// 角色

	/**
	 * 精灵（静／动）
	 */
	Vector<Sprite> sprites;

	Vector<Player>npcs;

	public GameCanvas() {
		NullRepaintManager.install();
		sprites = new Vector<Sprite>();
		npcs=new Vector<Player>();
		offscreenImage = new BufferedImage(GameMain.windowWidth, GameMain.windowHeight, BufferedImage.TYPE_USHORT_565_RGB);
		offsreenGraphics = offscreenImage.getGraphics();

		//bgImage = SpriteFactory.loadMap("map1.jpg");
		cursor = SpriteFactory.loadCursor("普通.was");
		clickAnim = SpriteFactory.loadCursor("水波.was");
		clickAnim.setVisible(false);
		
		//XXX init fireworks
//		fireworks=new Fireworks();
//		int rowCount = fireworks.getRowCount();
//		int colCount=fireworks.getColumnCount();
//		for (int r = 0; r < rowCount; r++) {
//			for (int c = 0; c < colCount; c++) {
//				fireworks.setCellGoods(r, c, 0x782F3F56);
//				fireworks.setCellEffect(r, c, 0x438BB629);
//			}
//		}
//		//1
//		int[][]sequence=null;
//		for (int i = 6; i >=0; i--) {			
//			sequence=new int[rowCount][colCount];
//			for (int row = i; row < rowCount-i; row++) {
//				sequence[row][i]=1;
//				sequence[row][colCount-1-i]=1;
//			}
//			for (int col = i; col < colCount-i; col++) {
//				sequence[i][col]=1;
//				sequence[rowCount-i-1][col]=1;
//			}
//			fireworks.addSequence(sequence);
//		}
//		fireworks.addSequence(sequence);
//		
//		fireworks.setLocation(100,300);
		
		setBackground(Color.BLACK);
		setForeground(Color.WHITE);		
		setIgnoreRepaint(true);
		setFocusable(true);
		requestFocus(true);
		setLayout(null);
	}
	
	private Fireworks fireworks;

	private long beginTime;
	
	public void draw(Graphics g) {
		// draw map
		if(bgImage!=null)
		offsreenGraphics.drawImage(bgImage, 0, 0, null);
		long currTime = System.currentTimeMillis();
		if (lastTime == 0) {
			lastTime = currTime;
			beginTime=currTime;
		}
		long elapsedTime = currTime - lastTime;
		// sprites
		for (Sprite sprite : sprites) {
			sprite.update(elapsedTime);
			sprite.draw(offsreenGraphics);
		}
		//XXX fireworks test!!
//		fireworks.updateToTime(currTime-beginTime);
//		fireworks.draw(offsreenGraphics);
		//npcs
		for (Player npc : npcs) {
			npc.update(elapsedTime);
			npc.draw(offsreenGraphics);
		}
		// update player
		if (player != null) {
			player.update(elapsedTime);
			player.draw(offsreenGraphics);
		}
		// update click effection
		if (clickAnim != null) {
			clickAnim.update(elapsedTime);
			clickAnim.draw(offsreenGraphics);
		}
		
		// update comps on the canvas
		Component[] comps = getComponents();
		for (int i = comps.length - 1; i >= 0; i--) {// reverse the z-order
			Component c = comps[i];
			Graphics g2 = offsreenGraphics.create(c.getX(), c.getY(), c.getWidth(), c.getHeight());
			c.paint(g2);
			g2.dispose();
		}
		// update cursor
		if (cursor != null) {
			Point p = getMousePosition();
			if (p != null) {
				cursor.setLocation(p);
			}
			cursor.update(elapsedTime);
			cursor.draw(offsreenGraphics);
		}
		lastTime = currTime;
		g.drawImage(offscreenImage, 0, 0, null);
		g.dispose();
	}

	
	public Player getPlayer() {
		return player;
	}

	public void click(Point p) {
		clickAnim.setLocation(p);
		clickAnim.setRepeat(1);
	}
}
