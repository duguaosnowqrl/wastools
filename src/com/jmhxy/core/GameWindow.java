package com.jmhxy.core;

import java.awt.Dimension;
import java.awt.DisplayMode;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Point;

import javax.swing.JFrame;

import com.jmhxy.animation.Player;
import com.jmhxy.animation.Sprite;


public class GameWindow extends JFrame {

	private static final long serialVersionUID = -8317898227965628232L;

	private DisplayMode displayMode;

	private GameCanvas gameCanvas;

	private GraphicsDevice device;

	private JFrame fullScreenWindow;

	Thread drawThread = new Thread() {
		public void run() {
			while (true) {
				gameCanvas.draw(gameCanvas.getGraphics());
				try {
					Thread.sleep(40);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}
	};
	public GameWindow(DisplayMode displayMode) {
		this.displayMode = displayMode;
		setResizable(false);
		//setIgnoreRepaint(true);
		gameCanvas = new GameCanvas();
		gameCanvas.setPreferredSize(new Dimension(displayMode.getWidth(), displayMode.getHeight()));
		setContentPane(gameCanvas);
		pack();
		setTitle(GameMain.applicationName);
		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		GraphicsEnvironment environment = GraphicsEnvironment.getLocalGraphicsEnvironment();
		device = environment.getDefaultScreenDevice();
		drawThread.setDaemon(true);
		drawThread.start();
	}

	public void setFullScreen() {
		setVisible(false);
		setState(JFrame.ICONIFIED);
		fullScreenWindow = new JFrame(GameMain.applicationName);
		fullScreenWindow.setContentPane(gameCanvas);
		fullScreenWindow.setUndecorated(true);
		fullScreenWindow.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		fullScreenWindow.setCursor(getCursor());
		device.setFullScreenWindow(fullScreenWindow);
		if (displayMode != null && device.isDisplayChangeSupported()) {
			try {
				device.setDisplayMode(displayMode);
			} catch (IllegalArgumentException ex) {
				ex.printStackTrace();
			}
		}
	}

	public void restoreScreen() {
		device.setFullScreenWindow(null);
		if (fullScreenWindow != null) {
			fullScreenWindow.dispose();
		}
		setState(JFrame.NORMAL);
		setContentPane(gameCanvas);
		pack();
		setVisible(true);
	}

	public boolean isFullScreen() {
		return device.getFullScreenWindow() != null;
	}

	public void addSprite(Sprite sprite) {
		gameCanvas.sprites.add(sprite);
	}

	public void addSprite(Sprite sprite, int x, int y) {
		sprite.setX(x);
		sprite.setY(y);
		gameCanvas.sprites.add(sprite);
	}

	/**
	 * 在(x,y)增加一个NPC
	 * @param npc
	 * @param x
	 * @param y
	 */
	public void addNPC(Player npc,int x,int y) {
		npc.setLocation(x,y);
		gameCanvas.npcs.add(npc);
	}
	
	public void addNPC(Player npc) {
		gameCanvas.npcs.add(npc);
	}
	
	public void setPlayer(Player player, int x, int y) {
		player.setLocation(x,y);
		setPlayer(player);
	}

	public GameCanvas getGameCanvas() {
		return gameCanvas;
	}

	public void setPlayer(Player player) {
		player.stop();
		gameCanvas.player=player;
	}
}
