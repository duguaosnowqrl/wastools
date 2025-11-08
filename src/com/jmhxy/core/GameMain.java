// 窗口 描述脚本设计
//TODO 1.元素的层次(Z-order)	-ok
//2.给NPC加武器				-ok
//3.editor          -ok
//4.聊天格式文本显示  	-ok
//5.人物动作      		-ok
//6.人物行走 
//7.增加播放控制器,控制动画的播放

//FIXME 1.相同Animation多次update问题 -ok
//2.全屏切换 可能导致刷新线程中断(换JFrame过程出现空指针graphics)
//3.GFormattedLabel计算出来的高度(Height)不足

package com.jmhxy.core;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.DisplayMode;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.WindowListener;
import java.awt.event.WindowStateListener;

import javax.swing.Action;
import javax.swing.ActionMap;
import javax.swing.ImageIcon;


public class GameMain {

	/**global action map*/
	private static ActionMap actionMap=new ActionMap();

	/**
	 * 动画播放每帧的间隔
	 */
	static final int ANIMATION_INTERVAL = 100;

//	private static EventProcessor eventProcessor;

	static String applicationName = "JavaMHXY - 飞燕逍遥";

	private static GameCanvas canvas;

	public static FontMetrics fontMetrics;

	private static GameWindow gameWindow;

	public static String homeURL;

	public static final Font TEXT_FONT = new Font("宋体", Font.PLAIN, 14);

	public static final Color TEXT_NAME_BGCOLOR = new Color(27, 26, 18);

	public static final Color TEXT_NAME_COLOR = new Color(118, 229, 128);

	public static final Font TEXT_NAME_FONT = new Font("宋体", Font.PLAIN, 16);

	public static final Color TEXT_NAME_NPC_COLOR = new Color(219,197,63);

//	public static void dispatchEvent(JXYEvent e) {
//		eventProcessor.put(e);
//	}

	static String version;

	public static int windowHeight;

	public static int windowWidth;

	/**
	 * 执行指定ActionCommand的Action
	 * @param source
	 * @param cmd动作的actiomCommand,而非类名
	 */
	public static void actionPerformed(Object source,String cmd) {
		Action action = actionMap.get(cmd);
		action.actionPerformed(new ActionEvent(source,ActionEvent.ACTION_PERFORMED,cmd));
	}

	public static void addWindowListener(WindowListener handler) {
		gameWindow.addWindowListener(handler);
	}

	public static void addWindowStateListener(WindowStateListener handler) {
		gameWindow.addWindowStateListener(handler);
	}

	public static void fullScreen() {
		if (gameWindow.isFullScreen()) {
			gameWindow.restoreScreen();
		} else {
			gameWindow.setFullScreen();
		}
	}

	public static ActionMap getActionMap() {
		return actionMap;
	}

	public static GameCanvas getGameCanvas() {
		return gameWindow.getGameCanvas();
	}
	public static void getTarget() {

	}

	public static GameWindow getWindow() {
		return gameWindow;
	}

	private static void loadGame(DisplayMode displayMode) {
		LoadingDialog loading = new LoadingDialog();
		loading.start();
		gameWindow = new GameWindow(displayMode);
		canvas=gameWindow.getGameCanvas();
		gameWindow.setLocationRelativeTo(null);
		fontMetrics = gameWindow.getFontMetrics(TEXT_NAME_FONT);
		
		// set invisible cursor
		Image blankImage = new ImageIcon("").getImage();
		Toolkit toolkit = Toolkit.getDefaultToolkit();
		Cursor blankCursor = toolkit.createCustomCursor(blankImage, new Point(0, 0), "blankCursor");
		gameWindow.setCursor(blankCursor);
		
		//eventProcessor = new EventProcessor();
		ScriptLoader.pretreatScripts("scripts/");
		ScriptLoader.load("GameCore.xml");
		
		gameWindow.setTitle(GameMain.applicationName);
		gameWindow.setVisible(true);
		loading.stop();
	}

	public static void main(String[] args) throws InterruptedException {
		final DisplayMode displayMode;
		int width = 640, height = 480;
		if (args.length == 3) {
			width = Integer.valueOf(args[0]);
			height = Integer.valueOf(args[1]);
			displayMode = new DisplayMode(width, height, Integer.valueOf(args[2]), DisplayMode.REFRESH_RATE_UNKNOWN);
		} else {
			displayMode = new DisplayMode(width, height, 16, DisplayMode.REFRESH_RATE_UNKNOWN);
		}
		GameMain.windowWidth=width;
		GameMain.windowHeight=height;
		loadGame(displayMode);
	}
	
	/**
	 * 显示或隐藏指定对话框
	 * @param autoSwap
	 */
	public static void showDialog(Component dialog) {
		if (dialog != null) {
			if (dialog.getParent() == canvas) {
				canvas.remove(dialog);
			} else {
				canvas.add(dialog);
				canvas.setComponentZOrder(dialog, 0);
			}
		}
	}
}
