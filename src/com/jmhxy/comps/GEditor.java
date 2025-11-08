package com.jmhxy.comps;

import java.awt.Color;

import javax.swing.JTextField;

import com.jmhxy.core.GameMain;

public class GEditor extends JTextField {

	private static final long serialVersionUID = 1L;

	public GEditor() {
		this("");
	}

	public GEditor(String text) {
		super(text);
		setFont(GameMain.TEXT_FONT);
		setForeground(Color.WHITE);
		setCaretColor(Color.WHITE);
		setBorder(null);
		setOpaque(false);
	}
}
