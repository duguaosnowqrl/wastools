package com.jmhxy.comps;

import java.awt.Color;
import java.awt.Graphics;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

import com.jmhxy.animation.Animation;
import com.jmhxy.core.GameMain;


public class GLabel extends JLabel {

	private static final long serialVersionUID = 7814113439988128271L;
	private Animation anim;
	private long startTime;
	
	public GLabel(Animation anim) {
		this(null,new ImageIcon(anim.getImage()),LEFT);
		this.anim=anim;
		startTime=System.currentTimeMillis();
		setSize(anim.getWidth(), anim.getHeight());
	}

	public GLabel(String text) {
		this(text,null,LEFT);
	}

	public GLabel(Icon image) {
		this(null,image,LEFT);
	}

	public GLabel(String text, int horizontalAlignment) {
		this(text,null, horizontalAlignment);
	}

	public GLabel(Icon image, int horizontalAlignment) {
		this(null,image, horizontalAlignment);
	}

	public GLabel(String text, Icon icon, int horizontalAlignment) {
		super(text, icon, horizontalAlignment);
		setIgnoreRepaint(true);
		setBorder(null);
//		setVerticalAlignment(CENTER);
//		setVerticalTextPosition(CENTER);
		//setForeground(Color.WHITE);
		setFont(GameMain.TEXT_FONT);
	}
	@Override
	public void paint(Graphics g) {
		if(anim!=null) {
			anim.updateToTime(System.currentTimeMillis()-startTime);
			setIcon(new ImageIcon(anim.getImage()));
		}
		super.paint(g);
	}

}
