package com.wildbean.wastools.comp;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
/**
 * 过滤树的数据模型
 * @author Langlauf
 * @date
 */
public class FilterTreeModel extends DefaultTreeModel {
	
	private static final long serialVersionUID = 1L;

	TreeFilter filter;

	public FilterTreeModel(TreeNode root, TreeFilter filter) {
		super(root);
		this.filter = filter;
	}

	public void setFiltered(boolean pass) {
		filter.setFiltered(pass);
		Object[] path = { root };
		int[] childIndices = new int[root.getChildCount()];
		Object[] children = new Object[root.getChildCount()];
		for (int i = 0; i < root.getChildCount(); i++) {
			childIndices[i] = i;
			children[i] = root.getChildAt(i);
		}
		fireTreeStructureChanged(this, path, childIndices, children);
	}

	public void setIncluded(String included) {
		filter.setIncluded(included);
		Object[] path = { root };
		int[] childIndices = new int[root.getChildCount()];
		Object[] children = new Object[root.getChildCount()];
		for (int i = 0; i < root.getChildCount(); i++) {
			childIndices[i] = i;
			children[i] = root.getChildAt(i);
		}
		fireTreeStructureChanged(this, path, childIndices, children);
	}

	public int getChildCount(Object parent) {
		int realCount = super.getChildCount(parent), filterCount = 0;
		;
		for (int i = 0; i < realCount; i++) {
			DefaultMutableTreeNode dmtn = (DefaultMutableTreeNode) super.getChild(parent, i);
			if (filter.pass(dmtn))
				filterCount++;
		}
		return filterCount;
	}

	public Object getChild(Object parent, int index) {
		int cnt = -1;
		for (int i = 0; i < super.getChildCount(parent); i++) {
			Object child = super.getChild(parent, i);
			if (filter.pass(child))
				cnt++;
			if (cnt == index)
				return child;
		}
		return null;
	}
}

