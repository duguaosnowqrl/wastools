package com.wildbean.wastools.core;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;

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
/**
 * 画布属性对话框
 * 
 * @author kylixs
 * 
 */
public class CanvasPreferences extends JDialog {
	private static final long serialVersionUID = 1L;

	private JLabel colorLabel;

	private JButton cancelButton;

	private JButton okButton;

	private JRadioButton transparentButton;

	private JTextField jtfName;

	private JComboBox cbxSize;

	private JRadioButton colorButton;

	private JTextField widthText;

	private JTextField heightText;

	private Canvas canvas;

	private static int count;

	private String canvasName;

	protected int canvasHeight;

	protected int canvasWidth;

	protected boolean approve;

	/**
	 * Auto-generated main method to display this JDialog
	 */
	public static void main(String[] args) {
		CanvasPreferences inst = new CanvasPreferences(null);
		inst.setVisible(true);
	}

	public void showDialog(Canvas canvas) {
		this.canvas = canvas;
		if (canvas != null) {
			widthText.setText(String.valueOf(canvas.getCanvasWidth()));
			heightText.setText(String.valueOf(canvas.getCanvasHeight()));
			colorLabel.setBackground(canvas.getCanvasBackground());
			colorButton.setSelected(!canvas.isTransparent());
			transparentButton.setSelected(canvas.isTransparent());
			jtfName.setText(canvas.getCanvasName());
			jtfName.setEditable(false);
			cbxSize.setSelectedIndex(5);
		} else {
			jtfName.setText("未命名-" + (++count));
			jtfName.setEditable(true);
			cbxSize.setSelectedIndex(0);
			transparentButton.setSelected(true);
		}
		approve=false;
		setLocationRelativeTo(getParent());
		setVisible(true);
	}

	public CanvasPreferences(JFrame parent) {
		super(parent,true);
		initGUI();
	}

	private void initGUI() {
		try {
			{
				this.setTitle("画布属性设置");
				this.setResizable(false);
				this.setModal(true);
				setDefaultCloseOperation(DISPOSE_ON_CLOSE);
				getContentPane().setLayout(null);
				{
					final JPanel jPanel1 = new JPanel();
					getContentPane().add(jPanel1);
					jPanel1.setBounds(14, 147, 364, 77);
					jPanel1.setBorder(BorderFactory.createTitledBorder("画布背景"));
					jPanel1.setLayout(null);
					{
						colorButton = new JRadioButton();
						jPanel1.add(colorButton);
						colorButton.setText("纯色(P)");
						colorButton.setMnemonic('P');
						colorButton.setBounds(14, 21, 84, 21);
					}
					{
						transparentButton = new JRadioButton();
						jPanel1.add(transparentButton);
						transparentButton.setText("透明(T)");
						transparentButton.setMnemonic('T');
						transparentButton.setBounds(14, 49, 84, 21);
					}
					{
						colorLabel = new JLabel();
						colorLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
						jPanel1.add(colorLabel);
						colorLabel.setText("请选择颜色");
						colorLabel.setBounds(98, 21, 231, 21);
						colorLabel.setBackground(new java.awt.Color(0, 64, 128));
						colorLabel.setOpaque(true);
						colorLabel.setForeground(new java.awt.Color(255, 255, 255));
						colorLabel.addMouseListener(new MouseAdapter() {
							public void mouseClicked(MouseEvent e) {
								if (colorLabel.isEnabled()) {
									Color c = JColorChooser.showDialog(CanvasPreferences.this,
											"请选择面板背景颜色", colorLabel.getBackground());
									if (c != null) {
										colorLabel.setBackground(c);
									}
								}
							}
						});
					}
					{
						ButtonGroup bg = new ButtonGroup();
						colorButton.addItemListener(new ItemListener() {
							public void itemStateChanged(ItemEvent evt) {
								colorLabel.setEnabled(colorButton.isSelected());
							}
						});
						bg.add(transparentButton);
						bg.add(colorButton);
						bg.setSelected(colorButton.getModel(), true);
					}
				}
				{
					okButton = new JButton();
					getContentPane().add(okButton);
					okButton.setText("确定(O)");
					okButton.setMnemonic('O');
					okButton.setBounds(63, 231, 91, 28);
					okButton.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent evt) {
							try {
								canvasWidth = Integer.parseInt(widthText.getText());
								canvasHeight = Integer.parseInt(heightText.getText());
								if (canvasWidth <= 0 || canvasHeight <= 0) {
									JOptionPane.showMessageDialog(getParent(), "画布宽度和高度必须>0!",
											"提示", JOptionPane.WARNING_MESSAGE);
									return;
								}
								if (canvas != null) {
									canvas.setCanvasSize(canvasWidth, canvasHeight, true);
									canvas.setCanvasBackground(colorLabel.getBackground());
									canvas.setTransparent(transparentButton.isSelected());
									// canvas.setCanvasName(jtfName.getText());
									// FIXE 更新viewport & title
									canvas.firePreferencesChange();
								}
								approve = true;
								dispose();
							} catch (Exception e) {
								e.printStackTrace();
								JOptionPane.showMessageDialog(getParent(), "输入有错误,请检查相关数字!", "错误",
										JOptionPane.ERROR_MESSAGE);
							}
						}
					});
				}
				{
					cancelButton = new JButton();
					getContentPane().add(cancelButton);
					cancelButton.setText("取消(C)");
					cancelButton.setMnemonic('C');
					cancelButton.setBounds(238, 231, 91, 28);
					cancelButton.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent evt) {
							dispose();
						}
					});
				}
				{
					JPanel jPanel2 = new JPanel();
					getContentPane().add(jPanel2);
					jPanel2.setBounds(14, 42, 364, 105);
					jPanel2.setBorder(BorderFactory.createTitledBorder(null, "画布大小",
							TitledBorder.LEADING, TitledBorder.TOP));
					jPanel2.setLayout(null);
					{
						widthText = new JTextField();
						jPanel2.add(widthText);
						widthText.setBounds(77, 49, 105, 21);
					}
					{
						JLabel jLabel1 = new JLabel();
						jPanel2.add(jLabel1);
						jLabel1.setText("宽度(W):");
						jLabel1.setDisplayedMnemonic('W');
						jLabel1.setLabelFor(widthText);
						jLabel1.setBounds(14, 49, 63, 21);
					}
					{
						heightText = new JTextField();
						jPanel2.add(heightText);
						heightText.setBounds(77, 77, 105, 21);
					}
					{
						JLabel jLabel2 = new JLabel();
						jPanel2.add(jLabel2);
						jLabel2.setText("高度(H):");
						jLabel2.setDisplayedMnemonic('H');
						jLabel2.setLabelFor(heightText);
						jLabel2.setBounds(14, 77, 63, 21);
					}
					{
						ComboBoxModel cbxSizeModel = new DefaultComboBoxModel(new String[] {
								"默认(320 x 240)", "矩形(180 x 150)", "中等矩形(300 x 250)",
								"大矩形(336 x 280)", "方形(250 x 250)", "自定" });
						cbxSize = new JComboBox();
						jPanel2.add(cbxSize);
						cbxSize.setModel(cbxSizeModel);
						cbxSize.setBounds(77, 21, 252, 21);
						cbxSize.addActionListener(new ActionListener() {
							public void actionPerformed(ActionEvent e) {
								int index = cbxSize.getSelectedIndex();
								switch (index) {
								case 0:
									widthText.setText("320");
									heightText.setText("240");
									break;
								case 1:
									widthText.setText("180");
									heightText.setText("150");
									break;
								case 2:
									widthText.setText("300");
									heightText.setText("250");
									break;
								case 3:
									widthText.setText("336");
									heightText.setText("280");
									break;
								case 4:
									widthText.setText("250");
									heightText.setText("250");
									break;
								default:
									break;
								}
							}
						});
					}
					{
						JLabel jLabel3 = new JLabel();
						jPanel2.add(jLabel3);
						jLabel3.setText("大小(S):");
						jLabel3.setDisplayedMnemonic('S');
						jLabel3.setLabelFor(cbxSize);
						jLabel3.setBounds(14, 21, 63, 21);
					}
					{
						JLabel jLabel5 = new JLabel();
						jPanel2.add(jLabel5);
						jLabel5.setText("像素");
						jLabel5.setBounds(189, 49, 63, 21);
					}
					{
						JLabel jLabel6 = new JLabel();
						jPanel2.add(jLabel6);
						jLabel6.setText("像素");
						jLabel6.setBounds(189, 77, 63, 21);
					}
				}
				{
					jtfName = new JTextField();
					getContentPane().add(jtfName);
					jtfName.setBounds(77, 14, 266, 21);
				}
				{
					JLabel jLabel4 = new JLabel();
					getContentPane().add(jLabel4);
					jLabel4.setText("名称(N):");
					jLabel4.setDisplayedMnemonic('N');
					jLabel4.setLabelFor(jtfName);
					jLabel4.setBounds(14, 14, 63, 21);
				}
			}
			setSize(400, 300);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public Canvas getCanvas() {
		Canvas canvas = null;
		if (approve) {
			canvas = new Canvas(canvasWidth, canvasHeight);
			canvas.setCanvasBackground(colorLabel.getBackground());
			canvas.setCanvasName(jtfName.getText());
			canvas.setTransparent(transparentButton.isSelected());
		}
		return canvas;
	}
}
