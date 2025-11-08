package com.jmhxy.comps;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JTextField;

import com.jmhxy.animation.Animation;
import com.jmhxy.core.GameMain;
import com.jmhxy.core.SpriteFactory;
import com.jmhxy.util.Utils;
import com.wildbean.wastools.core.WasTools;

public class GFormattedLabel extends JComponent {

	private static final long serialVersionUID = 336384462632376970L;

	private transient ArrayList<Object> sectionList;

	//private transient long startTime;

	private transient long currTime;

	private static HashMap<String, Animation> faceAnimations;
	static {
		faceAnimations = new HashMap<String, Animation>(100);
	}

	public GFormattedLabel() {
		this(null);
	}

	public GFormattedLabel(String text) {
		init();
		this.text = text;
		parseText(text);
	}
	
	private void init() {
		sectionList = new ArrayList<Object>();
		setBackground(Color.RED);
		setForeground(Color.BLUE);
		setIgnoreRepaint(true);
		setBorder(null);
		setOpaque(false);
		setSize(14 * 7, 16);
	}

	private void parseText(String text) {
		sectionList.clear();
		if (text == null)
			return;
		String section;
		Pattern pattern =
			Pattern.compile("#([RGBKYWnbur#]|[1-9]\\d|[0-9]|"
				+ "c[0-9A-Fa-f]?[0-9A-Fa-f]?[0-9A-Fa-f]?[0-9A-Fa-f]?[0-9A-Fa-f]?[0-9A-Fa-f]?)|" + "[^#]+");
		Matcher m = pattern.matcher(text);
		Animation anim;
		while (m.find()) {
			section = m.group();
			if (section.startsWith("#")) {
				anim = faceAnimations.get(section);
				if (anim == null && section.charAt(1) >= '0' && section.charAt(1) <= '9') {
					anim = SpriteFactory.loadAnimation("/Resources/表情/" + section + ".was");
					if (anim != null) {
						faceAnimations.put(section, anim);
					}
				}
				if (anim != null) {
					sectionList.add(anim);
				} else if (section.startsWith("#c")) {
					Color color = Color.decode("0x" + section.substring(2));
					sectionList.add(color);
				} else if (section.equals("#R")) {
					sectionList.add(Color.RED);
				} else if (section.equals("#G")) {
					sectionList.add(Color.GREEN);
				} else if (section.equals("#B")) {
					sectionList.add(Color.BLUE);
				} else if (section.equals("#W")) {
					sectionList.add(Color.WHITE);
				} else if (section.equals("#K")) {
					sectionList.add(Color.BLACK);
				} else if (section.equals("#Y")) {
					sectionList.add(Color.YELLOW);
				} else if (section.equals("#r")) {
					// line swap
					sectionList.add(new Integer(-1));
				} else if (section.equals("#n")) {
					// FIXME reset
					sectionList.add(Color.WHITE);
					// } else {
					// sectionList.add(section);
				}
			} else {
				sectionList.add(section);
			}
		}
	}
	
	public void update(long elapsedTime) {
		currTime+=elapsedTime;
		int totalDuration = getTotalDuration();
		if(currTime<0)currTime+=totalDuration;
		else if(currTime>totalDuration)currTime%=totalDuration;
	}

	@Override
	public void paint(Graphics g) {
		g.setFont(GameMain.TEXT_FONT);
		g.setColor(Color.WHITE);
		int maxwidth = getWidth(), rowWidth = 0, y = 0, rowHeight = 0;
		int count = sectionList.size(), start = 0, x = 0;
		for (int i = 0; i < count; i++) {
			Object obj = sectionList.get(i);
			if (obj instanceof String) {
				String str = (String) obj;
				FontMetrics fm = g.getFontMetrics();
				rowHeight = Math.max(rowHeight, fm.getHeight());
				int dx = fm.stringWidth(str);
				if (rowWidth + dx <= maxwidth) {
					rowWidth += dx;
				} else {
					Point p = paintFormattedText(g, x, y, maxwidth, rowHeight, start, i + 1);
					start = i + 1;
					rowWidth = p.x;
					rowHeight = fm.getHeight();
					x = p.x;
					y = p.y;
				}
			} else if (obj instanceof Animation) {
				Animation anim = (Animation) obj;
				if (anim.getWidth() + rowWidth > maxwidth) {
					paintFormattedText(g, x, y, maxwidth, rowHeight, start, i);
					start = i;
					x = 0;
					y += rowHeight;
					rowWidth = anim.getWidth();
					rowHeight = anim.getHeight();
				} else {
					rowHeight = Math.max(rowHeight, anim.getHeight());
					rowWidth += anim.getWidth();
				}
			} else if (obj instanceof Integer) {// line swap
				paintFormattedText(g, x, y, maxwidth, rowHeight, start, i + 1);
				start = i;
				x = 0;
				y += rowHeight;
				rowWidth = 0;
				rowHeight = 0;
			}
		}
		paintFormattedText(g, x, y, maxwidth, rowHeight, start, count);
	}

	private String lastStr;

	private String text;

	private Point paintFormattedText(Graphics g, int x, int y, int width, int rowh, int start, int end) {
		FontMetrics fm = g.getFontMetrics();
		if (lastStr != null) {
			g.drawString(lastStr, 0, y + rowh-fm.getLeading());
			lastStr = null;
		}
		for (int i = start; i < end; i++) {
			Object obj = sectionList.get(i);
			if (obj instanceof String) {
				String str = (String) obj;
				int len = str.length();
				int begin = 0, index, dx = 0;
				for (index = 0; index < len;) {
					dx = fm.charWidth(str.charAt(index));
					while (x + dx <= width) {
						if (++index >= len)
							break;
						dx += fm.charWidth(str.charAt(index));
					}
					String s = str.substring(begin, index);
					if (i == end - 1 && index >= len && x + dx < width && sectionList.size() > end) {
						lastStr = s;
						Object nextObj = sectionList.get(end);
						if (nextObj instanceof Animation) {
							Animation anim = (Animation) nextObj;
							if (anim.getWidth() + x + dx > width) {
								g.drawString(s, x, y + rowh-fm.getLeading());
								lastStr = null;
							}
						}
					} else {
						g.drawString(s, x, y + rowh-fm.getLeading());
					}

					if (index < len || x + dx == width) {
						begin = index;
						x = 0;
						y += rowh;
						rowh = fm.getHeight();
					} else {
						x += fm.stringWidth(s);
					}
				}
			} else if (obj instanceof Color) {
				g.setColor((Color) obj);
			} else if (obj instanceof Animation) {
				Animation anim = (Animation) obj;
				anim.updateToTime(currTime);
				g.drawImage(anim.getImage(), x, y + rowh - anim.getHeight()+fm.getLeading(), null);
				x += anim.getWidth();
			}
		}
		return new Point(x, y);
	}

	public static void main(String[] args) {
		String text = "#35这是#52#r一个#R《梦幻西游》#B#52#r聊天#r格式文本:#G大家#c008000新#R年#Y事#G事#B如#R意#B#u好!#35#52#R恭贺新禧！！";
		final JFrame frame = new JFrame("GFormattedLabelText");
		frame.setBackground(Color.BLACK);
		final GFormattedLabel label = new GFormattedLabel(text);
		label.setLocation(10, 10);
		frame.add(label);
		final JTextField textField = new JTextField();
		textField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				label.setFormattedText(textField.getText());
			}
		});
		frame.add(textField, BorderLayout.SOUTH);
		frame.setSize(400, 300);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.setVisible(true);
		Thread update = new Thread() {
			@Override
			public void run() {
				try {
					while (true) {
						label.repaint();
						sleep(100);
					}
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		};
		update.setDaemon(true);
		update.start();
	}

	public void setFormattedText(String text) {
		this.text = text;
		parseText(text);
	}

	public Dimension computeSize(int maxwidth) {
		if (text == null)
			return new Dimension(0, 0);
		int rowWidth = 0, y = 0, rowHeight = 0;
		int count = sectionList.size(), start = 0, x = 0;
		BufferedImage temp = new BufferedImage(maxwidth, 16, BufferedImage.TYPE_USHORT_565_RGB);
		Graphics g = temp.getGraphics();
		g.setFont(GameMain.TEXT_FONT);
		FontMetrics fm = g.getFontMetrics(g.getFont());
		for (int i = 0; i < count; i++) {
			Object obj = sectionList.get(i);
			if (obj instanceof String) {
				String str = (String) obj;
				rowHeight = Math.max(rowHeight, fm.getHeight());
				int dx = fm.stringWidth(str);
				if (rowWidth + dx <= maxwidth) {
					rowWidth += dx;
				} else {
					Point p = paintFormattedText(g, x, y, maxwidth, rowHeight, start, i + 1);
					start = i + 1;
					rowWidth = p.x;
					rowHeight = fm.getHeight();
					x = p.x;
					y = p.y;
				}
			} else if (obj instanceof Animation) {
				Animation anim = (Animation) obj;
				if (anim.getWidth() + rowWidth > maxwidth) {
					paintFormattedText(g, x, y, maxwidth, rowHeight, start, i);
					start = i;
					x = 0;
					y += rowHeight;
					rowWidth = anim.getWidth();
					rowHeight = anim.getHeight();
				} else {
					rowHeight = Math.max(rowHeight, anim.getHeight());
					rowWidth += anim.getWidth();
				}
			} else if (obj instanceof Integer) {// line swap
				paintFormattedText(g, x, y, maxwidth, rowHeight, start, i + 1);
				start = i;
				x = 0;
				y += rowHeight;
				rowWidth = 0;
				rowHeight = 0;
			}
		}
		Point p = paintFormattedText(g, x, y, maxwidth, rowHeight, start, count);
		if (y == 0)
			maxwidth = p.x;
		//FIXME height!!1
		return new Dimension(maxwidth, y + rowHeight+fm.getDescent());
	}
	
	public int getFrameCount() {
		int count=1;
		for (Object obj : sectionList) {
			if (obj instanceof Animation) {
				Animation anim = (Animation) obj;
				count=Math.max(count, anim.getFrameCount());
			}
		}
		return count;
	}

	public void updateToTime(long totalTime) {
		currTime=totalTime;
		int totalDuration = getTotalDuration();
		if(currTime<0)currTime+=totalDuration;
		else if(currTime>totalDuration)currTime%=totalDuration;
	}
	private void readObject(ObjectInputStream s) throws IOException {
		init();
		try {
			setFormattedText((String) s.readObject());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void writeObject(ObjectOutputStream s) throws IOException {
		s.writeObject(text);
	}
	
	public int getTotalDuration() {
		return getFrameCount()*WasTools.FRAME_INTERVAL;
	}

	public int getFrameIndex() {
		return (int) (currTime/WasTools.FRAME_INTERVAL);
	}
}
