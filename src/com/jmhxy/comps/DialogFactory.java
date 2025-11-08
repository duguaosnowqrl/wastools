/*
 *TODO 窗口面板 与 系统的交互设计
 */
package com.jmhxy.comps;

import java.util.TreeMap;

import com.jmhxy.core.ScriptLoader;

public class DialogFactory {

	private DialogFactory() {
		// cann't new an instance
	}

	/** <dialog id, dialog instance> */
	private static TreeMap<String, GDialog> dialogs = new TreeMap<String, GDialog>();

	/** <dialog id,script filename> */
	private static TreeMap<String, String> dialogScripts = new TreeMap<String, String>();

	public static GDialog getDialog(String id) {
		GDialog dialog = null;
		if (id == null || id.length() == 0)
			return null;
		// reuse the dialog
		dialog = dialogs.get(id);
		if (dialog != null)
			return dialog;
		// not found,create one
		String filename = dialogScripts.get(id);
		if (filename != null) {
			ScriptLoader.load(filename);
			dialog = dialogs.get(id);
		}
		return dialog;
	}

	public static void addDialog(String id, GDialog dlg) {
		if (id != null && dlg != null)
			dialogs.put(id, dlg);
	}

	public static void addScript(String id, String filename) {
		if (id != null && filename != null)
			dialogScripts.put(id, filename);
	}
}
