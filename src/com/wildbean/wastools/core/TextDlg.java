package com.wildbean.wastools.core;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToolBar;
import javax.swing.plaf.basic.BasicArrowButton;
import com.jmhxy.comps.ChatFloatPanel;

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
public class TextDlg extends javax.swing.JDialog {

	private static final long serialVersionUID = 1L;

	private JToolBar toolBar;

	private JButton btnFont;
	private JTextArea jtaInput;
	private JScrollPane jScrollPane1;
	private JButton btnPreview;
	private JButton btnCancel;
	private JButton btnOK;
	private JPanel btnPanel;

	private JButton btnSize;

	private JButton btnColor;

	private JComboBox cbxTextType;

	private JPanel inputPanel;

	private JPanel previewPanel;
	
	private ChatFloatPanel mhxyTextPanel;
	
	private String text;

	private class EventHandler implements ActionListener,KeyListener{
		public void actionPerformed(ActionEvent e) {
			//String cmd=e.getActionCommand();
			Object source=e.getSource();
			if(source==jtaInput) {
			}else if(source==btnPreview) {
				mhxyTextPanel.setText(jtaInput.getText());
			}else if(source==btnOK) {
				mhxyTextPanel.setText(jtaInput.getText());
				text=jtaInput.getText();
				dispose();
			}else if(source==btnCancel) {
				dispose();
			}else if(source==cbxTextType) {
			}
		}

		public void keyPressed(KeyEvent e) {
			if(e.getKeyCode()==KeyEvent.VK_ENTER) {
				mhxyTextPanel.setText(jtaInput.getText());
				e.consume();
			}
		}
		public void keyReleased(KeyEvent e) {
		}

		public void keyTyped(KeyEvent e) {
		}
	}
	private EventHandler eventHandler=new EventHandler();

	/**
	 * Auto-generated main method to display this JDialog
	 */
	public static void main(String[] args) {
		TextDlg inst = new TextDlg(null);
		inst.setVisible(true);
		System.exit(0);
	}

	public TextDlg(JFrame frame) {
		super(frame,true);
		initGUI();
		setLocationRelativeTo(frame);
		jtaInput.setText("示例文本#56");
		btnPreview.doClick();
	}

	private void initGUI() {
		try {
			{
				this.setTitle("Text");
				getContentPane().add(getToolBar(), BorderLayout.NORTH);
				getContentPane().add(getPreviewPanel(), BorderLayout.CENTER);
				getContentPane().add(getInputPanel(), BorderLayout.SOUTH);
			}
			setDefaultCloseOperation(DISPOSE_ON_CLOSE);
			setSize(400, 300);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public JPanel getPreviewPanel() {
		if (previewPanel == null) {
			previewPanel = new JPanel();
			mhxyTextPanel=new ChatFloatPanel();
			mhxyTextPanel.setBorder(BorderFactory.createEtchedBorder());
			previewPanel.add(mhxyTextPanel);
			Thread update = new Thread() {
				public void run() {
					try {
						while (mhxyTextPanel!=null) {
							mhxyTextPanel.update(WasTools.FRAME_INTERVAL);
							previewPanel.repaint();
							sleep(100);
						}
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
			};
			update.setDaemon(true);
			update.start();
		}
		return previewPanel;
	}

	public JPanel getInputPanel() {
		if (inputPanel == null) {
			inputPanel = new JPanel();
			BorderLayout inputPanelLayout = new BorderLayout();
			inputPanel.setLayout(inputPanelLayout);
			inputPanel.setPreferredSize(new java.awt.Dimension(392,92));
			{
				jScrollPane1 = new JScrollPane();
				inputPanel.add(jScrollPane1, BorderLayout.CENTER);
				jtaInput = new JTextArea();
				jtaInput.addKeyListener(eventHandler);
				jtaInput.setLineWrap(true);
				jScrollPane1.setViewportView(jtaInput);
			}
			{
				btnPanel = new JPanel();
				FlowLayout btnPanelLayout = new FlowLayout();
				btnPanelLayout.setAlignment(FlowLayout.RIGHT);
				btnPanelLayout.setHgap(20);
				inputPanel.add(getBtnPanel(), BorderLayout.SOUTH);
				btnPanel.setLayout(btnPanelLayout);
				{
					btnOK = new JButton();
					btnPanel.add(btnOK);
					btnOK.setText("确定");
					btnOK.addActionListener(eventHandler);
				}
				{
					btnCancel = new JButton();
					btnPanel.add(btnCancel);
					btnCancel.setText("取消");
					btnCancel.addActionListener(eventHandler);
				}
				{
					btnPreview = new JButton();
					btnPanel.add(btnPreview);
					btnPreview.setText("预览");
					btnPreview.addActionListener(eventHandler);
				}
			}
		}
		return inputPanel;
	}

	public JToolBar getToolBar() {
		if (toolBar == null) {
			toolBar = new JToolBar();
			toolBar.setFloatable(false);
			{
				cbxTextType = new JComboBox(new String[] {"普通文本","梦幻西游"});
				cbxTextType.setMaximumSize(new Dimension(75,24));
				cbxTextType.addActionListener(eventHandler);
				toolBar.add(cbxTextType);
			}
			{
				btnFont = new JButton();
				toolBar.add(btnFont);
				btnFont.setText("Font");
			}
			{
				btnColor = new JButton();
				toolBar.add(btnColor);
				btnColor.setText("Color");
			}
			{
				btnSize = new JButton();
				toolBar.add(btnSize);
				btnSize.setText("size");
			}
		}
		return toolBar;
	}
	
	public JPanel getBtnPanel() {
		return btnPanel;
	}

	public String getText() {
		return text;
	}
	
	/**
	 * get the chat panel and remove it 
	 * @return
	 */
	public ChatFloatPanel removeChatPanel() {
		ChatFloatPanel tmp = mhxyTextPanel;
		mhxyTextPanel=null;
		return tmp;
	}

}
