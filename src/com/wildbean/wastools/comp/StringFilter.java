package com.wildbean.wastools.comp;

import javax.swing.tree.DefaultMutableTreeNode;

public class StringFilter implements TreeFilter {
	boolean pass = false;

	private String included;

	public boolean pass(Object obj) {
		if (pass)
			return true;
		if (included != null && included.length() > 0 && obj instanceof DefaultMutableTreeNode) {
			DefaultMutableTreeNode node = (DefaultMutableTreeNode) obj;
			if (node.isLeaf()) {
				String nodeText = node.toString();
				return nodeText.indexOf(included) >= 0;
			}
		}
		return true;
	}

	public void setFiltered(boolean pass) {
		this.pass = pass;
	}

	public boolean isFiltered() {
		return pass;
	}

	public void setIncluded(String included) {
		this.included = included;
	}
}