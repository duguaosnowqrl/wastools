package com.jmhxy.animation;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.io.Serializable;
import java.util.Vector;

import com.jmhxy.core.SpriteFactory;

public class Fireworks  implements Serializable{

	private static final long serialVersionUID = 1L;

	class CellObject {
		Animation goods;

		Animation effect;
	}

	private static final int DELAY_INTERVAL = 100;

	private int maxSequence;

	private int columnCount;

	private int rowCount;

	private int x;

	private int y;

	// 列间差值
	private int cx;

	private int cy;

	// 行间差值
	private int rx;

	private int ry;

	private CellObject[][] table;

	private Vector<int[][]> sequence;

	private int cellWidth = 17;

	private int cellHeight = 19;

	private int[][] currentSequence;

	public Fireworks(int rows, int cols, int sequences) {
		maxSequence = sequences;
		rowCount = rows;
		columnCount = cols;
		table = new CellObject[columnCount][rowCount];
		sequence = new Vector<int[][]>(maxSequence);
		sequence.add(new int[rowCount][columnCount]);
		// cell
		setCellSize(17, 19);
	}

	/**
	 * 设置单元格大小并根据其更新行/列间距增量
	 * 
	 * @param width
	 * @param height
	 */
	public void setCellSize(int width, int height) {
		cellWidth = width;
		cellHeight = height;
		double radian1 = 63.0 / 180 * Math.PI;
		double radian2 = 63.0 / 180 * Math.PI;
		// 列间差值
		cx = (int) (cellWidth * Math.sin(radian1));
		cy = -(int) (cellWidth * Math.cos(radian1));
		// 行间差值
		rx = (int) (cellHeight * Math.sin(radian2));
		ry = (int) (cellHeight * Math.cos(radian2));
	}

	public Fireworks() {
		this(13, 13, 50);
	}

	public void setCellGoods(int row, int col, int goodsID) {
		CellObject cellObject = table[row][col];
		if (cellObject == null) {
			cellObject = new CellObject();
			table[row][col] = cellObject;
		}
		cellObject.goods = SpriteFactory.getAnimationByID(goodsID);
	}

	public int getCellGoods(int row, int col) {
		CellObject cellObject = table[row][col];
		if (cellObject == null || cellObject.goods == null)
			return -1;
		return cellObject.goods.getId();
	}

	public void setCellEffect(int row, int col, int effectID) {
		CellObject cellObject = table[row][col];
		if (cellObject == null) {
			cellObject = new CellObject();
			table[row][col] = cellObject;
		}
		cellObject.effect = SpriteFactory.getAnimationByID(effectID);

	}

	public int getCellEffect(int row, int col) {
		CellObject cellObject = table[row][col];
		if (cellObject == null || cellObject.effect == null)
			return -1;
		return cellObject.effect.getId();
	}

	public void setSequence(int index, int[][] snap) {
		if (sequence.size() < index + 1) {
			sequence.setSize(index + 1);
		}
		sequence.set(index, snap);
	}

	public int[][] getSequence(int index) {
		int[][] snap = sequence.get(index);
		return (snap == null) ? new int[columnCount][rowCount] : snap;
	}

	public void addSequence(int[][] snap) {
		sequence.add(snap);
	}

	public void removeSequence(int index) {
		sequence.remove(index);
	}

	public void removeSequence(int begIndex, int endIndex) {
		for (int i = begIndex; i < endIndex; i++) {
			sequence.remove(begIndex);
		}
	}

	public int getColumnCount() {
		return columnCount;
	}

	public int getRowCount() {
		return rowCount;
	}

	/**
	 * 从第0帧开始计算，更新到playTime时间后的帧
	 * 
	 * @param playTime
	 */
	public void updateToTime(long playTime) {
		// 获得当前序列
		if (sequence.size() > 0) {
			int seqIndex = (int) Math.ceil(playTime / DELAY_INTERVAL) % sequence.size();
			currentSequence = sequence.get(seqIndex);
		}
		// 更新动画
		for (int r = 0; r < rowCount; r++) {
			for (int c = 0; c < columnCount; c++) {
				try {
					table[r][c].goods.updateToTime(playTime);
				} catch (Exception e) {
				}
				try {
					table[r][c].effect.updateToTime(playTime);
				} catch (Exception e) {
				}
			}
		}
	}

	// public Image getImage() {
	// return null;
	// }
	/**
	 * 将组合烟花当前帧内容画到画布上
	 * 
	 * @param g
	 */
	public void draw(Graphics g) {
		Animation anim;
		Graphics2D g2 = (Graphics2D) g;
		for (int r = 0; r < rowCount; r++) {
			for (int c = 0; c < columnCount; c++) {
				// draw 特效
				anim = getCellEffectAnimation(r, c);
				if (anim != null) {
					g.drawImage(anim.getImage(), x - anim.getCenterX() + rx * r + cx * c, y - anim.getCenterY() + ry
						* r + cy * c, null);
				}
				// g2.setComposite();
				// draw 花/石
				anim = getCellGoodsAnimation(r, c);
				if (anim != null) {
					Image image;
					if (currentSequence != null && currentSequence[r][c] != 0) {
						// brighten image
						image = anim.getBrightenImage();
					} else {
						image = anim.getImage();
					}
					g2.drawImage(image, x - anim.getCenterX() + rx * r + cx * c,
						y - anim.getCenterY() + ry * r + cy * c, null);
				}
			}
		}
	}

	private Animation getCellEffectAnimation(int row, int col) {
		try {
			return table[row][col].effect;
		} catch (Exception e) {
			return null;
		}
	}

	private Animation getCellGoodsAnimation(int row, int col) {
		try {
			return table[row][col].goods;
		} catch (Exception e) {
			return null;
		}
	}

	public void setLocation(int x, int y) {
		this.x = x;
		this.y = y;
	}

}
