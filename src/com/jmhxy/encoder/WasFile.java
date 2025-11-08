package com.jmhxy.encoder;

public class WasFile {
	/** 文件ID */
	public int id;

	/** 文件大小 */
	public int size;

	/** 文件数据偏移地址 */
	protected int offset;

	/** 文件剩余空间 */
	protected int space;

	/** 名字(注释) */
	public String name;

	public WdfFile parent;

	@Override
	public String toString() {
		return name == null ? Integer.toHexString(id).toUpperCase() : name;
	}
}
