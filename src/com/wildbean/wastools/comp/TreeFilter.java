package com.wildbean.wastools.comp;

public interface TreeFilter {
	public boolean pass(Object obj);

	public void setFiltered(boolean pass);

	public boolean isFiltered();

	public void setIncluded(String included);

}
