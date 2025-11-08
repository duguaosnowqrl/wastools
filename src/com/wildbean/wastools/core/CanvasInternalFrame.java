package com.wildbean.wastools.core;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.jmhxy.layout.CenterLayout;

/**
 * This code was edited or generated using CloudGarden's Jigloo SWT/Swing GUI
 * Builder, which is free for non-commercial use. If Jigloo is being used
 * commercially (ie, by a corporation, company or business for any purpose
 * whatever) then you should purchase a license for each developer using Jigloo.
 * Please visit www.cloudgarden.com for details. Use of Jigloo implies
 * acceptance of these licensing terms. A COMMERCIAL LICENSE HAS NOT BEEN
 * PURCHASED FOR THIS MACHINE, SO JIGLOO OR THIS CODE CANNOT BE USED LEGALLY FOR
 * ANY CORPORATE OR COMMERCIAL PURPOSE.
 */
public class CanvasInternalFrame extends javax.swing.JInternalFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private Canvas canvas;

	private JPanel statusPanel;

	private JButton btnPlay;

	private JButton btnNext;

	private JButton btnPervious;

	private JButton btnFirstFrame;

	private JComboBox cbxZoom;

	private static final String FRAME_FIRST = "first frame";

	private static final String FRAME_NEXT = "next frame";

	private static final String FRAME_PERV = "pervious frame";

	private static final String FRAME_PLAY_OR_STOP = "play or stop";

	private static final String CANVAS_ZOOM = "zoom canvas";
	private JLabel lblFrameIndex;
	
	private class EventHandler implements ActionListener,PropertyChangeListener {

		public void actionPerformed(ActionEvent e) {
			String cmd = e.getActionCommand();
			if (FRAME_FIRST.equals(cmd)) {
				canvas.firstFrame();
			} else if (FRAME_NEXT.equals(cmd)) {
				canvas.nextFrame();
			} else if (FRAME_PERV.equals(cmd)) {
				canvas.prevFrame();
			} else if (FRAME_PLAY_OR_STOP.equals(cmd)) {
				if (canvas.isPlaying())
					canvas.pause();
				else
					canvas.play();
			} else if (CANVAS_ZOOM.equals(cmd)) {
				// TODO zoom!
			}
		}

		public void propertyChange(PropertyChangeEvent evt) {
			String cmd=evt.getPropertyName();
			if(Canvas.CANVAS_FRAME_INDEX.equals(cmd)) {
				lblFrameIndex.setText(String.valueOf(canvas.getFrameIndex()));
			}
		}
		
	}

	private EventHandler eventHandler = new EventHandler();

	public Canvas getCanvas() {
		return canvas;
	}

	public CanvasInternalFrame(int width, int height) {
		super("未命名", true, true, true, true);
		canvas = new Canvas(width, height);
		canvas.setCanvasName("未命名");
		initGUI();
		autoResize(width, height);
		canvas.addPropertyChangeListener(eventHandler);
	}

	/**
	 * 调整画布到合适大小
	 * 
	 * @param width
	 * @param height
	 */
	public void autoResize(int width, int height) {
		width += 10;
		height += 35+14;
		if (width < 150)
			width = 150;// min size
		if (height < 140)
			height = 140;
		setSize(width, height);
	}

	public CanvasInternalFrame(CanvasImage canvasImage, String name){
		this(new Canvas(canvasImage),name);
	}
	
	public CanvasInternalFrame(Canvas canvas, String name) {
		super("",true,true,true,true);
		this.canvas = canvas;
		initGUI();
		setTitle(name);
		autoResize(canvas.getCanvasWidth(), canvas.getCanvasHeight());
		canvas.addPropertyChangeListener(eventHandler);
	}

	private void initGUI() {
		try {
			setMinimumSize(new Dimension(170, 140));
			JPanel panel = new JPanel(new CenterLayout());
			panel.add("CenterLayout", canvas);// must be this way
			panel.setBackground(Color.LIGHT_GRAY);
			final JScrollPane scroll = new JScrollPane(panel);
			scroll.setBorder(null);
			canvas.addPropertyChangeListener(Canvas.UPDATE_PREFERENCES, new PropertyChangeListener() {
				public void propertyChange(PropertyChangeEvent evt) {
					scroll.getViewport().setViewSize((Dimension) evt.getNewValue());
					setTitle(canvas.getCanvasName());
				}
			});
			getContentPane().add(scroll, BorderLayout.CENTER);
			getContentPane().add(getStatusPanel(), BorderLayout.SOUTH);
			cbxZoom.setSelectedIndex(3);
			setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
			setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * 状态栏面板,包括控制工具条
	 * 
	 * @return
	 */
	private Component getStatusPanel() {
		if (statusPanel == null) {
			statusPanel = new JPanel();
			FlowLayout statusPanelLayout = new FlowLayout();
			statusPanelLayout.setAlignment(FlowLayout.LEFT);
			statusPanelLayout.setVgap(0);
			statusPanelLayout.setHgap(1);
			statusPanel.setLayout(statusPanelLayout);
			statusPanel.setPreferredSize(new java.awt.Dimension(10, 14));
			statusPanel.add(getCbxZoom());
			statusPanel.add(getBtnFirstFrame());
			statusPanel.add(getBtnPervious());
			statusPanel.add(getBtnPlay());
			statusPanel.add(getBtnNext());
			{
				lblFrameIndex = new JLabel("1",JLabel.CENTER);
				lblFrameIndex.setPreferredSize(new Dimension(20,14));
				statusPanel.add(lblFrameIndex);
			}

		}
		return statusPanel;
	}

	private JComboBox getCbxZoom() {
		if (cbxZoom == null) {
			ComboBoxModel cbxZoomModel = new DefaultComboBoxModel(new String[] { "400%", "300%", "200%", "100%", "50%",
					"25%" });
			cbxZoom = new JComboBox(cbxZoomModel);
			cbxZoom.setPreferredSize(new java.awt.Dimension(50, 14));
			cbxZoom.setFont(new java.awt.Font("Tahoma", 0, 10));
			cbxZoom.setActionCommand(CANVAS_ZOOM);
			cbxZoom.addActionListener(eventHandler);
		}
		return cbxZoom;
	}

	private JButton getBtnFirstFrame() {
		if (btnFirstFrame == null) {
			btnFirstFrame = new JButton();
			btnFirstFrame.setText("<<");
			btnFirstFrame.setToolTipText("第一帧");
			btnFirstFrame.setPreferredSize(new java.awt.Dimension(20, 14));
			btnFirstFrame.setFont(new java.awt.Font("Tahoma", 0, 10));
			btnFirstFrame.setMargin(new java.awt.Insets(0, 0, 0, 0));
			btnFirstFrame.setActionCommand(FRAME_FIRST);
			btnFirstFrame.addActionListener(eventHandler);
		}
		return btnFirstFrame;
	}

	private JButton getBtnPervious() {
		if (btnPervious == null) {
			btnPervious = new JButton();
			btnPervious.setText("<|");
			btnPervious.setToolTipText("前一帧");
			btnPervious.setPreferredSize(new java.awt.Dimension(20, 14));
			btnPervious.setFont(new java.awt.Font("Tahoma", 0, 10));
			btnPervious.setMargin(new java.awt.Insets(0, 0, 0, 0));
			btnPervious.setActionCommand(FRAME_PERV);
			btnPervious.addActionListener(eventHandler);
		}
		return btnPervious;
	}

	private JButton getBtnPlay() {
		if (btnPlay == null) {
			btnPlay = new JButton();
			btnPlay.setText(">");
			btnPlay.setToolTipText("播放/停止");
			btnPlay.setPreferredSize(new java.awt.Dimension(20, 14));
			btnPlay.setFont(new java.awt.Font("Tahoma", 0, 10));
			btnPlay.setMargin(new java.awt.Insets(0, 0, 0, 0));
			btnPlay.setActionCommand(FRAME_PLAY_OR_STOP);
			btnPlay.addActionListener(eventHandler);
		}
		return btnPlay;
	}

	private JButton getBtnNext() {
		if (btnNext == null) {
			btnNext = new JButton();
			btnNext.setText("|>");
			btnNext.setToolTipText("后一帧");
			btnNext.setPreferredSize(new java.awt.Dimension(20, 14));
			btnNext.setFont(new java.awt.Font("Tahoma", 0, 10));
			btnNext.setMargin(new java.awt.Insets(0, 0, 0, 0));
			btnNext.setActionCommand(FRAME_NEXT);
			btnNext.addActionListener(eventHandler);
		}
		return btnNext;
	}

}
