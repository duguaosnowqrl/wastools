package com.jmhxy.core;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import com.jmhxy.comps.GDialog;


/**
 * 事件处理器
 * 
 * @author Langlauf
 * @date
 * @deprecated
 */
public class EventProcessor {

	private Thread processingThread;

	private LinkedBlockingQueue<JXYEvent> eventQueue;

	private GameCanvas gameCanvas;

	public EventProcessor() {
		eventQueue = new LinkedBlockingQueue<JXYEvent>();
		initThread();
		gameCanvas=GameMain.getGameCanvas();
	}

	private void initThread() {
		processingThread = new Thread() {
			@Override
			public void run() {
				JXYEvent event = null;
				GDialog dlg = null;
				while (true) {//TODO add more events' process method
					try {
						// get a event and do it
						event = eventQueue.poll(1000, TimeUnit.MILLISECONDS);
						if (event != null) {
							switch (event.id) {
							case JXYEvent.DLG_FIGURE_STATE:
//								dlg = DialogFactory.getDialog(GDialog.DLG_FIGURE_STATE);
								break;
							case JXYEvent.DLG_CALL_ANIMAL:
								break;
							case JXYEvent.DLG_CALL_ANIMAL_ATTRIB:
								break;
							case JXYEvent.DLG_CALL_ANIMAL_ENDOWMENT:
								break;

							}
							if (dlg != null) {
								if (dlg.getParent()==gameCanvas) {
									gameCanvas.remove(dlg);
								} else {
									gameCanvas.add(dlg);
									gameCanvas.setComponentZOrder(dlg, 0);
								}
							}
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
		};
		processingThread.setDaemon(true);
		processingThread.start();
	}

	/**
	 * 将待处理事件放入处理器的队列
	 * 
	 */
	public void put(JXYEvent event) {
		try {
			eventQueue.put(event);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
}
