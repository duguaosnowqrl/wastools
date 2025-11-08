package com.jmhxy.encoder;

import java.io.BufferedWriter;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.util.Collections;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.Vector;

import com.jmhxy.util.WasFileComparator;

public class WdfFile {

	RandomAccessFile fileHandler;

	static final String FILE_TAG = "PFDW";

	int fileCount;

	private Vector<WasFile> fileList;

	private String filename;

	private TreeMap<Integer, WasFile> fileMapping = new TreeMap<Integer, WasFile>();

	/**
	 * 判断打开的文件是否为WDF文件
	 * 
	 * @param raf
	 * @return
	 * @throws IOException
	 */
	private boolean isWdfFile(RandomAccessFile raf) throws IOException {
		byte[] buf = new byte[4];
		raf.seek(0);
		raf.read(buf);
		String fid = new String(buf);
		return fid.equals(FILE_TAG);
	}

	public WdfFile(String filename) {
		try {
			this.filename = filename;
			fileHandler = new RandomAccessFile(filename, "r");
			if (!isWdfFile(fileHandler))
				throw new IllegalArgumentException("这个不是WDF格式的文件！");
			fileCount = readInt(fileHandler);
			int offset = readInt(fileHandler);
			fileHandler.seek(offset);
			fileList = new Vector<WasFile>(fileCount);
			for (int i = 0; i < fileCount; i++) {
				WasFile node = new WasFile();
				node.id = readInt(fileHandler);
				node.offset = readInt(fileHandler);
				node.size = readInt(fileHandler);
				node.space = readInt(fileHandler);
				node.parent=this;
				fileList.add(node);
				fileMapping.put(node.id, node);
			}
			
			String strDescFilename = filename.substring(filename.lastIndexOf(File.separatorChar));
			strDescFilename = "Resources/namelists/"+strDescFilename + ".ini";
			loadIniFile(new File(strDescFilename));
		} catch (Exception e) {
			System.err.println("打开WDF文件出错：" + filename);
			e.printStackTrace();
		}
	}

	/**
	 * 加载ini配置(注释)文件
	 * 
	 * @param filename
	 * @throws Exception
	 */
	public void loadIniFile(File iniFile) throws Exception {
	    System.out.println("load desc: "+iniFile.getAbsolutePath());
		if (iniFile.exists()) {
			Scanner scanner = new Scanner(new FileInputStream(iniFile));
			scanner.useDelimiter("(\r\n)|(\n\r)|[\n\r=]");
			String tag = scanner.next();
			int uid;
			String str, alias;
			if (tag.startsWith("[Resource]")) {
				while (scanner.hasNext()) {
					scanner.skip("(\r\n)|(\n\r)|[\n\r=]");
					str = scanner.next();
					uid = parseInt(str, 16);
					scanner.skip("(\r\n)|(\n\r)|[\n\r=]");
					alias = scanner.next().trim();
					WasFile wasfile = fileMapping.get(uid);
					if (wasfile != null) {
						wasfile.name = alias;
					}
				}
			}
			scanner.close();
			//sort!!
			sort(WasFileComparator.SORT_NAME);
		}
	}

	/**
	 * 保存ini文件
	 * 
	 * @param filename
	 */
	public void saveIniFile(File iniFile) {
		BufferedWriter writer = null;
		try {
			writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(iniFile)));
			writer.write("[Resource]\r\n");
			for (WasFile node : fileList) {
				if (node.name != null && node.name.length() > 0) {
					writer.write(Integer.toHexString(node.id).toUpperCase());
					writer.write('=');
					writer.write(node.name);
					writer.write("\r\n");
				}
			}			
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			try {
				writer.close();
			} catch (IOException e) {
			}
		}
	}

	/**
	 * 清除所有结点的标记(alias)
	 *
	 */
	public void clearAllMark() {
		for (int i = 0; i < fileList.size(); i++) {
			fileList.get(i).name=null;
		}
	}
	/**
	 * 忽略溢出的数字串解释
	 * 
	 * @param s
	 * @param radix
	 * @return
	 * @throws NumberFormatException
	 */
	public static int parseInt(String s, int radix) throws NumberFormatException {
		if (s == null) { throw new NumberFormatException("null"); }

		if (radix < Character.MIN_RADIX) { throw new NumberFormatException("radix " + radix
			+ " less than Character.MIN_RADIX"); }

		if (radix > Character.MAX_RADIX) { throw new NumberFormatException("radix " + radix
			+ " greater than Character.MAX_RADIX"); }

		int result = 0;
		boolean negative = false;
		int i = 0, max = s.length();
		int limit;
		//int multmin;
		int digit;

		if (max > 0) {
			if (s.charAt(0) == '-') {
				negative = true;
				limit = Integer.MIN_VALUE;
				i++;
			} else {
				limit = -Integer.MAX_VALUE;
			}
			//multmin = limit / radix;
			if (i < max) {
				digit = Character.digit(s.charAt(i++), radix);
				if (digit < 0) {
					throw new NumberFormatException("For input string: \"" + s + "\"");
				} else {
					result = -digit;
				}
			}
			while (i < max) {
				// Accumulating negatively avoids surprises near MAX_VALUE
				digit = Character.digit(s.charAt(i++), radix);
				if (digit < 0) { throw new NumberFormatException("For input string: \"" + s + "\""); }
				// if (result < multmin) { throw new NumberFormatException("For input string: \"" + s + "\""); }
				result *= radix;
				if (result < limit + digit) { throw new NumberFormatException("For input string: \"" + s + "\""); }
				result -= digit;
			}
		} else {
			throw new NumberFormatException("For input string: \"" + s + "\"");
		}
		if (negative) {
			if (i > 1) {
				return result;
			} else { /* Only got "-" */
				throw new NumberFormatException("For input string: \"" + s + "\"");
			}
		} else {
			return -result;
		}
	}

	public int readInt(InputStream is) throws IOException {
		int ch1, ch2, ch3, ch4;
		ch1 = is.read();
		ch2 = is.read();
		ch3 = is.read();
		ch4 = is.read();
		if ((ch1 | ch2 | ch3 | ch4) < 0)
			throw new EOFException();
		return ((ch4 << 24) + (ch3 << 16) + (ch2 << 8) + (ch1 << 0));
	}

	public int readInt(RandomAccessFile is) throws IOException {
		int ch1, ch2, ch3, ch4;
		ch1 = is.read();
		ch2 = is.read();
		ch3 = is.read();
		ch4 = is.read();
		if ((ch1 | ch2 | ch3 | ch4) < 0)
			throw new EOFException();
		return ((ch4 << 24) + (ch3 << 16) + (ch2 << 8) + (ch1 << 0));
	}

	public Vector<WasFile> getFileList() {
		return fileList;
	}

	public int getFileCount() {
		return fileCount;
	}
	/**
	 * 排序 
	 * @param type
	 */
	public void sort(int type) {
		WasFileComparator.setSortType(type);
		Collections.sort(fileList,WasFileComparator.getInstance());
	}
	
	public byte[] getFileData(WasFile fnode) throws IOException {
		byte[] data = null;
		if (fnode != null) {
			data = new byte[fnode.size];
			fileHandler.seek(fnode.offset);
			fileHandler.readFully(data);
		}
		return data;
	}

	public byte[] getFileData(int uid) throws IOException {
		return getFileData(fileMapping.get(uid));
	}

	@Override
	public String toString() {
		return filename;
	}

	/**
	 * 设置别名<br>
	 * 加载ini时使用
	 */
	public void setAlias(int uid, String alias) {
		WasFile fnode = fileMapping.get(uid);
		fnode.name = alias;
	}

	public String getName() {
		return filename;
	}
}
