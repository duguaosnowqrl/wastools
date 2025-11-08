package com.jmhxy.core;

/**
 * Java MHXY Event Type
 * 
 * @author Langlauf
 * @date
 * @deprecated
 */
public class JXYEvent {
	/** 退出游戏 */
	public final static int GAME_EXIT = 0x0;

	/** 关闭对话框 */
	public final static int DLG_GAME_CLOSING = 0xFFF;

	/** 人物状态 */
	public static final int DLG_FIGURE_STATE = 0x100;

	/** 好友列表 */
	public static final int DLG_FRIENDS_LIST = 0x101;

	/** 好友属性 */
	public static final int DLG_FRIENDS_ATTRIB = 0x102;

	/** 给予对话框 */
	public static final int DLG_GIVE = 0x103;

	/** 宠物对话框 */
	public static final int DLG_PET = 0x104;

	/** 道具行囊 */
	public static final int DLG_PROPS_PACKERS = 0x105;

	/** 收信息 */
	public static final int DLG_RECE_MSG = 0x106;

	/** 发送信件 */
	public static final int DLG_SEND_MSG = 0x107;

	/** 召唤兽 */
	public static final int DLG_CALL_ANIMAL = 0x108;

	/** 召唤兽资质 */
	public static final int DLG_CALL_ANIMAL_ENDOWMENT = 0x109;

	/** 召唤兽属性 */
	public static final int DLG_CALL_ANIMAL_ATTRIB = 0x110;

	/** 系统设置 */
	public static final int DLG_SYS_SETTING = 0x111;

	/** 任务提示 */
	public static final int DLG_TASK_HINT = 0x112;

	public int id;

	public JXYEvent(int id) {
		this.id=id;
	}
}
