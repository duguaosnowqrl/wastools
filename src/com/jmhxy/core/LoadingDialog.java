package com.jmhxy.core;

import javax.swing.JDialog;
import javax.swing.JLabel;

public class LoadingDialog extends JDialog {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private long beginTime;
	public LoadingDialog() {
		setTitle("Loading");
		setSize(200, 100);
		JLabel label = new JLabel("Loading, wait a moment...");
		label.setHorizontalAlignment(JLabel.CENTER);
		add(label);
		setLocationRelativeTo(null);
	}
	public void start() {
		beginTime=System.currentTimeMillis();
		System.out.println("starting...");
		setVisible(true);
	}
	public void stop() {
		long endTime=System.currentTimeMillis();
		System.out.println("game loaded! total "+(endTime-beginTime)+"ms");
		dispose();
	}
}
