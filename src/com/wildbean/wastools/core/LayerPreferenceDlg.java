package com.wildbean.wastools.core;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JSeparator;
import javax.swing.JTextField;

/**
* This code was edited or generated using CloudGarden's Jigloo
* SWT/Swing GUI Builder, which is free for non-commercial
* use. If Jigloo is being used commercially (ie, by a corporation,
* company or business for any purpose whatever) then you
* should purchase a license for each developer using Jigloo.
* Please visit www.cloudgarden.com for details.
* Use of Jigloo implies acceptance of these licensing terms.
* A COMMERCIAL LICENSE HAS NOT BEEN PURCHASED FOR
* THIS MACHINE, SO JIGLOO OR THIS CODE CANNOT BE USED
* LEGALLY FOR ANY CORPORATE OR COMMERCIAL PURPOSE.
*/
public class LayerPreferenceDlg extends javax.swing.JDialog implements ActionListener {
	private JLabel jLabel1;
	private JTextField jtfLayerName;
	private CanvasImage image;
	private JLabel jLabel2;
	private JLabel jLabel3;
	private JLabel jLabel4;
	private JLabel lblSize;
	private JLabel lblInfo;
	private JLabel jLabel5;
	private JButton btnCancel;
	private JButton btnOK;
	private JSeparator jSeparator2;
	private JLabel jLabel6;
	private JLabel lblFrameCount;
	private JLabel lblLacation;
	private JLabel lblType;
	private JSeparator jSeparator1;

	public LayerPreferenceDlg(JFrame frame, CanvasImage image) {
		super(frame,true);
		this.image=image;
		initGUI();
		setLocationRelativeTo(frame);
		jtfLayerName.setText(image.getName());
		lblType.setText(image.getTypeName());
		lblLacation.setText(image.getX()+","+image.getY());
		lblSize.setText(image.getWidth()+","+image.getHeight());
		lblFrameCount.setText(String.valueOf(image.getFrameCount()));
		lblInfo.setText(image.getInfo());
	}
	
	private void initGUI() {
		try {
			setDefaultCloseOperation(DISPOSE_ON_CLOSE);
			setTitle("图层属性");
			getContentPane().setLayout(null);
			{
				jLabel1 = new JLabel();
				getContentPane().add(jLabel1);
				jLabel1.setText("图层名称");
				jLabel1.setBounds(14, 14, 63, 28);
			}
			{
				jtfLayerName = new JTextField();
				getContentPane().add(jtfLayerName);
				jtfLayerName.setBounds(77, 14, 294, 28);
			}
			{
				jSeparator1 = new JSeparator();
				getContentPane().add(jSeparator1);
				jSeparator1.setBounds(14, 56, 357, 7);
			}
			{
				jLabel2 = new JLabel();
				getContentPane().add(jLabel2);
				jLabel2.setText("类型");
				jLabel2.setBounds(14, 70, 63, 28);
			}
			{
				lblType = new JLabel();
				getContentPane().add(lblType);
				lblType.setText("type");
				lblType.setBounds(77, 70, 294, 28);
			}
			{
				jLabel3 = new JLabel();
				getContentPane().add(jLabel3);
				jLabel3.setText("位置");
				jLabel3.setBounds(14, 98, 63, 28);
			}
			{
				jLabel4 = new JLabel();
				getContentPane().add(jLabel4);
				jLabel4.setText("大小");
				jLabel4.setBounds(14, 126, 63, 28);
			}
			{
				lblLacation = new JLabel();
				getContentPane().add(lblLacation);
				lblLacation.setText("x,y");
				lblLacation.setBounds(77, 98, 294, 28);
			}
			{
				lblSize = new JLabel();
				getContentPane().add(lblSize);
				lblSize.setText("w,h");
				lblSize.setBounds(77, 126, 294, 28);
			}
			{
				jLabel5 = new JLabel();
				getContentPane().add(jLabel5);
				jLabel5.setText("帧数");
				jLabel5.setBounds(14, 154, 63, 28);
			}
			{
				lblFrameCount = new JLabel();
				getContentPane().add(lblFrameCount);
				lblFrameCount.setText("count");
				lblFrameCount.setBounds(77, 154, 301, 28);
			}
			{
				jLabel6 = new JLabel();
				getContentPane().add(jLabel6);
				jLabel6.setText("其它");
				jLabel6.setBounds(14, 182, 63, 28);
			}
			{
				lblInfo = new JLabel();
				getContentPane().add(lblInfo);
				lblInfo.setText("info");
				lblInfo.setBounds(77, 182, 301, 28);
			}
			{
				jSeparator2 = new JSeparator();
				getContentPane().add(jSeparator2);
				jSeparator2.setBounds(14, 210, 357, 7);
			}
			{
				btnOK = new JButton();
				getContentPane().add(btnOK);
				btnOK.setText("OK");
				btnOK.setBounds(70, 224, 84, 28);
				btnOK.addActionListener(this);
			}
			{
				btnCancel = new JButton();
				getContentPane().add(btnCancel);
				btnCancel.setText("Cancel");
				btnCancel.setBounds(252, 224, 84, 28);
				btnCancel.addActionListener(this);
			}
			setSize(400, 300);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void actionPerformed(ActionEvent e) {
		Object source = e.getSource();
		if(source==btnOK) {
			image.setName(jtfLayerName.getText());
			dispose();
		}else if(source==btnCancel) {
			dispose();
		}
		
	}

}
