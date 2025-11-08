package com.wildbean.wastools.core;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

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
public class GifExportPreferences extends javax.swing.JDialog {
	private JRadioButton jLabel1;
	private JPanel jPanel1;
	private JLabel jLabel4;
	private JLabel jLabel8;
	private JLabel jLabel7;
	private JLabel jLabel6;
	private JButton jButton3;
	private JButton jButton2;
	private JButton jButton1;
	private JTextField jTextField4;
	private JLabel jLabel5;
	private JComboBox jComboBox1;
	private JTextField jTextField3;
	private JLabel jLabel3;
	private JLabel jLabel2;
	private JCheckBox jCheckBox1;
	private JTextField jTextField2;
	private JRadioButton jRadioButton1;
	private JTextField jTextField1;

	/**
	* Auto-generated main method to display this JDialog
	*/
	public static void main(String[] args) {
		JFrame frame = new JFrame();
		GifExportPreferences inst = new GifExportPreferences(frame);
		inst.setVisible(true);
	}
	
	public GifExportPreferences(JFrame frame) {
		super(frame);
		initGUI();
		setLocationRelativeTo(frame);
	}
	
	public GifExportPreferences(JFrame parent, Canvas canvas) {
		initGUI();
		
		
		setLocationRelativeTo(parent);
	}

	private void initGUI() {
		try {
			{
				this.setTitle("\u5bfc\u51faGIF");
				this.setResizable(false);
				setDefaultCloseOperation(DISPOSE_ON_CLOSE);
				getContentPane().setLayout(null);
				{
					jPanel1 = new JPanel();
					jPanel1.setLayout(null);
					getContentPane().add(jPanel1);
					jPanel1.setBounds(14, 14, 364, 77);
					jPanel1.setBorder(BorderFactory.createTitledBorder("\u5ef6\u65f6"));
					{
						jLabel1 = new JRadioButton();
						jPanel1.add(jLabel1);
						jLabel1.setText("\u6bcf\u5e16\u5ef6\u65f6(ms)");
						jLabel1.setBounds(14, 21, 105, 21);
					}
					{
						jTextField1 = new JTextField();
						jPanel1.add(jTextField1);
						jTextField1.setText("100");
						jTextField1.setBounds(126, 21, 91, 21);
					}
					{
						jRadioButton1 = new JRadioButton();
						jPanel1.add(jRadioButton1);
						jRadioButton1.setText("\u6bcf\u79d2\u5e16\u6570(fps)");
						jRadioButton1.setBounds(14, 49, 105, 21);
					}
					{
						jTextField2 = new JTextField();
						jPanel1.add(jTextField2);
						jTextField2.setText("10");
						jTextField2.setBounds(126, 49, 91, 21);
					}
					{
						jLabel8 = new JLabel();
						jPanel1.add(jLabel8);
						jLabel8.setText("(delay=1000/fps)");
						jLabel8.setBounds(224, 49, 119, 21);
					}
				}
				{
					jCheckBox1 = new JCheckBox();
					getContentPane().add(jCheckBox1);
					jCheckBox1.setText("\u900f\u660e\u989c\u8272");
					jCheckBox1.setBounds(14, 98, 84, 21);
				}
				{
					jLabel2 = new JLabel();
					getContentPane().add(jLabel2);
					jLabel2.setText("\u8bf7\u9009\u62e9\u989c\u8272");
					jLabel2.setBounds(105, 98, 126, 21);
					jLabel2.setHorizontalAlignment(SwingConstants.CENTER);
					jLabel2.setForeground(new java.awt.Color(255,255,255));
					jLabel2.setBackground(new java.awt.Color(0,0,0));
					jLabel2.setOpaque(true);
				}
				{
					jLabel3 = new JLabel();
					getContentPane().add(jLabel3);
					jLabel3.setText("\u64ad\u653e\u6b21\u6570");
					jLabel3.setBounds(21, 154, 77, 21);
				}
				{
					jTextField3 = new JTextField();
					getContentPane().add(jTextField3);
					jTextField3.setText("0");
					jTextField3.setBounds(105, 154, 126, 21);
				}
				{
					jLabel4 = new JLabel();
					getContentPane().add(jLabel4);
					jLabel4.setText("GIF\u8d28\u91cf");
					jLabel4.setBounds(21, 126, 77, 21);
				}
				{
					ComboBoxModel jComboBox1Model = new DefaultComboBoxModel(new String[] { "Item One", "Item Two" });
					jComboBox1 = new JComboBox();
					getContentPane().add(jComboBox1);
					jComboBox1.setModel(jComboBox1Model);
					jComboBox1.setBounds(105, 126, 126, 21);
				}
				{
					jLabel5 = new JLabel();
					getContentPane().add(jLabel5);
					jLabel5.setText("\u4fdd\u5b58\u8def\u5f84");
					jLabel5.setBounds(21, 189, 77, 21);
				}
				{
					jTextField4 = new JTextField();
					getContentPane().add(jTextField4);
					jTextField4.setBounds(105, 189, 252, 21);
				}
				{
					jButton1 = new JButton();
					getContentPane().add(jButton1);
					jButton1.setText("...");
					jButton1.setBounds(357, 189, 21, 21);
				}
				{
					jButton2 = new JButton();
					getContentPane().add(jButton2);
					jButton2.setText("\u786e\u5b9a");
					jButton2.setBounds(70, 231, 84, 28);
				}
				{
					jButton3 = new JButton();
					getContentPane().add(jButton3);
					jButton3.setText("\u53d6\u6d88");
					jButton3.setBounds(224, 231, 84, 28);
				}
				{
					jLabel6 = new JLabel();
					getContentPane().add(jLabel6);
					jLabel6.setText("(0\u8868\u793a\u65e0\u9650\u5faa\u73af)");
					jLabel6.setBounds(238, 154, 140, 21);
				}
				{
					jLabel7 = new JLabel();
					getContentPane().add(jLabel7);
					jLabel7.setText("(1-\u6700\u597d\uff0c20-\u6700\u5dee)");
					jLabel7.setBounds(238, 126, 140, 21);
				}
			}
			setSize(400, 300);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
