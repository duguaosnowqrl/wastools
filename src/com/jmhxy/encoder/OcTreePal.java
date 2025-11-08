package com.jmhxy.encoder;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Vector;

public class OcTreePal {
	public class OcTree {
		public OcTree pChildren[], pParent;

		int m_iChildren, m_iRef, m_iIndex, m_Red, m_Green, m_Blue;

		public OcTree() {
			pChildren = new OcTree[8];
			m_iChildren = 0;
			m_iRef = 0;
			m_Red = 0;
			m_Blue = 0;
		}

		public boolean isLeaf() {
			return m_iChildren == 0;
		}

		public boolean isRev2nd() {
			boolean isR = false;
			int i;
			for (i = 0; i < 8; i++)
				if (pChildren[i] != null) {
					isR = true;
					if (!pChildren[i].isLeaf()) {
						isR = false;
						break;
					}
				}
			return isR;
		}

		public void SumChildren() {
			for (int i = 0; i < 8; i++)
				if (pChildren[i] != null) {
					m_iRef += pChildren[i].m_iRef;
					m_Red += pChildren[i].m_Red;
					m_Green += pChildren[i].m_Green;
					m_Blue += pChildren[i].m_Blue;
				}
		}
	}

	private class MyComparator implements Comparator {
		public int compare(Object o1, Object o2) {
			// TODO Auto-generated method stub
			int r1, r2;
			r1 = ((OcTree) o1).m_iRef;
			r2 = ((OcTree) o2).m_iRef;
			if (r1 < r2)
				return 1;
			else if (r1 > r2)
				return -1;
			else
				return 0;
		}
	}

	public short[] Pal;

	private int m_iColor, m_PalIndex;

	private OcTree pOctroot;

	private Vector<OcTree> m_Rev2ndNodes;

	public OcTreePal(List<byte[]> frames) {
		pOctroot = new OcTree();
		m_Rev2ndNodes = new Vector<OcTree>();
		int i, size;
		m_iColor = 0;
		size = frames.size();
		for (i = 0; i < size; i++)
			BuildOctree(frames.get(i));
		ReduceTo256();
		BuildPal();
	}
	public OcTreePal() {
		pOctroot = new OcTree();
		m_Rev2ndNodes = new Vector<OcTree>();
		m_iColor=0;
	}
	
	public void addFrame(byte[]frame) {
		BuildOctree(frame);
	}
	
	public short[]getPalette(){
		ReduceTo256();
		BuildPal();
		return Pal;
	}

	public int getColorIndex(int r, int g, int b) {
		int i, val;
		OcTree pNode = pOctroot;
		for (i = 7; i >= 0; i--) {
			val = (r >> i) & 1;
			val = (val << 1) | ((g >> i) & 1);
			val = (val << 1) | ((b >> i) & 1);
			if (pNode.pChildren[val] == null)
				break;
			pNode = pNode.pChildren[val];
		}
		return pNode.m_iIndex;
	}

	private void BuildOctree(byte[] frame) {
		int i, j, red, green, blue, val;
		OcTree pOctreeNode;
		for (i = 0; i < frame.length;) {
			// Get the value of RGB
			red = frame[i];
			green = frame[i + 1];
			blue = frame[i + 2];
			// Insert to Octree
			pOctreeNode = pOctroot;
			for (j = 7; j >= 0; j--) {
				val = (red >> j) & 1;
				val = (val << 1) | ((green >> j) & 1);
				val = (val << 1) | ((blue >> j) & 1);
				if (pOctreeNode.pChildren[val] == null) {
					pOctreeNode.pChildren[val] = new OcTree();
					pOctreeNode.pChildren[val].pParent = pOctreeNode;
				}
				pOctreeNode = pOctreeNode.pChildren[val];
			}
			if (pOctreeNode.m_iRef == 0)
				m_iColor++;
			pOctreeNode.m_iRef++;
			pOctreeNode.m_Red += red;
			pOctreeNode.m_Green += green;
			pOctreeNode.m_Blue += blue;
			// Move to the next pixel
			// Without using Pitch!!
			//XXX image type
			i += 3;
		}
	}

	private void ReduceTo256() {
		int i;
		if (m_iColor < 256)
			return;
		BuildVector(pOctroot);
		Collections.sort(m_Rev2ndNodes, new MyComparator());
		while (true) {
			OcTree pNode = (OcTree) m_Rev2ndNodes.lastElement();
			for (i = 0; i < 8; i++)
				if (pNode.pChildren[i] != null) {
					m_iColor--;
					pNode.pChildren[i] = null;
				}
			m_iColor++;
			if (m_iColor < 256)
				break;
			m_Rev2ndNodes.remove(m_Rev2ndNodes.size() - 1);
			if (pNode.pParent.isRev2nd()) {
				pNode = pNode.pParent;
				pNode.SumChildren();
				for (i = m_Rev2ndNodes.size() - 1; i >= 0; i--)
					if ((m_Rev2ndNodes.get(i)).m_iRef >= pNode.m_iRef) {
						m_Rev2ndNodes.add(i + 1, pNode);
						break;
					}
			}
		}
	}

	private void BuildPal() {
		Pal = new short[256];
		m_PalIndex = 0;
		BuildPalIt(pOctroot);
	}

	private void BuildVector(OcTree pNode) {
		if (pNode.isRev2nd()) {
			pNode.SumChildren();
			m_Rev2ndNodes.add(pNode);
		} else {
			for (int i = 0; i < 8; i++)
				if (pNode.pChildren[i] != null)
					// It may be better if using heap
					// But for laze
					BuildVector(pNode.pChildren[i]);
		}
	}

	private void BuildPalIt(OcTree pNode) {
		short color;
		if (pNode.isLeaf()) {
			if(pNode.m_iRef>0) {
			pNode.m_Red /= pNode.m_iRef;
			pNode.m_Green /= pNode.m_iRef;
			pNode.m_Blue /= pNode.m_iRef;
			}
			pNode.m_iIndex = m_PalIndex;
			color = (short) (pNode.m_Red >> 3);
			color = (short) ((color << 6) | (pNode.m_Green >> 2));
			color = (short) ((color << 5) | (pNode.m_Blue >> 3));
			Pal[m_PalIndex] = color;
		} else {
			for (int i = 0; i < 8; i++)
				if (pNode.pChildren[i] != null)
					BuildPalIt(pNode.pChildren[i]);
		}
	}
}
