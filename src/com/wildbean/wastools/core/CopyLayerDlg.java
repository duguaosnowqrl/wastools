package com.wildbean.wastools.core;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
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
public class CopyLayerDlg extends javax.swing.JDialog {
	private JPanel srcPanel;
	private JPanel destPanel;
	private JTextField jtfDestCanvasName;
	private JComboBox cbxDestCanvas;
	private JTextField jtfDestName;
	private JLabel lblSrcName;
	private JButton btnCancel;
	private JButton btnOK;
	private CanvasImage canvasImage;
	private List<Canvas> canvasList;
	private Canvas destCanvas;
	private boolean isNewCanvas;
	private CanvasImage srcImage;
	
	private class EventHandler implements ActionListener{


		public void actionPerformed(ActionEvent e) {
			//String cmd=e.getActionCommand();
			Object source=e.getSource();
			if(source==cbxDestCanvas) {
				jtfDestCanvasName.setEditable(!(cbxDestCanvas.getSelectedItem()  instanceof Canvas));
			}else if(source==btnOK) {
				canvasImage.setName(jtfDestName.getText());
				try {
					destCanvas= (Canvas) cbxDestCanvas.getSelectedItem();
					int index=destCanvas.indexOfImage(srcImage);
					if(index==-1)index=0;
					destCanvas.addImage(index,canvasImage,false);
				}catch (Exception ex) {
					//new canvas
					destCanvas=new Canvas(canvasImage);
					destCanvas.setCanvasName(jtfDestCanvasName.getText());
					isNewCanvas=true;
				}
				dispose();
			}else if(source==btnCancel) {
				dispose();
			}
		}
	}
	private EventHandler eventHandler=new EventHandler();

	
	public CopyLayerDlg(JFrame frame,CanvasImage image,List<Canvas>canvasList) {
		super(frame,true);
		//copy canvas image
		this.srcImage=image;
		this.canvasImage=image.clone();
		this.canvasList=canvasList;
		initGUI();
		setLocationRelativeTo(frame);
		configure();
	}
	
	private void configure() {
		lblSrcName.setText(canvasImage.getName());
		jtfDestName.setText(canvasImage.getName()+" 副本");
		DefaultComboBoxModel cbxModel = new DefaultComboBoxModel(canvasList.toArray());
		cbxModel.addElement("新建");
		cbxDestCanvas.setModel(cbxModel);	
	}

	private void initGUI() {
		try {
			{
				getContentPane().setLayout(null);
				getContentPane().add(getSrcPanel());
				getContentPane().add(getDestPanel());
				{
					btnOK = new JButton();
					getContentPane().add(btnOK);
					btnOK.setText("确定(O)");
					btnOK.setMnemonic('O');
					btnOK.setBounds(70, 231, 80, 28);
					btnOK.addActionListener(eventHandler);
				}
				{
					btnCancel = new JButton();
					getContentPane().add(btnCancel);
					btnCancel.setText("取消(C)");
					btnCancel.setMnemonic('C');
					btnCancel.setBounds(252, 231, 80, 28);
					btnCancel.addActionListener(eventHandler);
				}
			}
			setTitle("复制图层");
			setDefaultCloseOperation(DISPOSE_ON_CLOSE);
			pack();
			setSize(400, 300);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public JPanel getSrcPanel() {
		if(srcPanel==null) {
			srcPanel = new JPanel();
			srcPanel.setLayout(null);
			srcPanel.setBounds(14, 14, 364, 91);
			srcPanel.setBorder(BorderFactory.createTitledBorder("源"));
			{
				JLabel jLabel1 = new JLabel();
				srcPanel.add(jLabel1);
				jLabel1.setText("复制:");
				jLabel1.setBounds(14, 21, 63, 28);
				jLabel1.setSize(63, 24);
			}
			{
				lblSrcName = new JLabel();
				srcPanel.add(lblSrcName);
				lblSrcName.setBounds(77, 21, 273, 28);
				lblSrcName.setSize(273, 24);
			}
			{
				jtfDestName = new JTextField();
				srcPanel.add(jtfDestName);
				jtfDestName.setBounds(77, 49, 273, 28);
				jtfDestName.setSize(273, 24);
			}
			{
				JLabel jLabel2 = new JLabel();
				srcPanel.add(jLabel2);
				jLabel2.setText("重命名(R):");
				jLabel2.setDisplayedMnemonic('R');
				jLabel2.setBounds(14, 49, 63, 28);
				jLabel2.setSize(63, 24);
				jLabel2.setLabelFor(jtfDestName);
			}
		}
		return srcPanel;
	}
	
	public JPanel getDestPanel() {
		if(destPanel==null){
			destPanel = new JPanel();
			destPanel.setLayout(null);
			destPanel.setBounds(14, 119, 364, 98);
			destPanel.setBorder(BorderFactory.createTitledBorder("目的"));
			{
				cbxDestCanvas = new JComboBox();
				destPanel.add(cbxDestCanvas);
				cbxDestCanvas.setBounds(77, 21, 273, 28);
				cbxDestCanvas.setSize(273, 24);
				cbxDestCanvas.addActionListener(eventHandler);
			}
			{
				JLabel jLabel3 = new JLabel();
				destPanel.add(jLabel3);
				jLabel3.setText("画布(D):");
				jLabel3.setDisplayedMnemonic('D');
				jLabel3.setBounds(14, 21, 63, 28);
				jLabel3.setSize(63, 24);
				jLabel3.setLabelFor(cbxDestCanvas);
			}
			{
				jtfDestCanvasName = new JTextField();
				destPanel.add(jtfDestCanvasName);
				jtfDestCanvasName.setBounds(77, 56, 273, 28);
				jtfDestCanvasName.setSize(273, 24);
				jtfDestCanvasName.setEditable(false);
			}
			{
				JLabel jLabel4 = new JLabel();
				destPanel.add(jLabel4);
				jLabel4.setText("名称(N):");
				jLabel4.setDisplayedMnemonic('N');
				jLabel4.setBounds(14, 56, 63, 21);
				jLabel4.setLabelFor(jtfDestCanvasName);
			}
		}
		return destPanel;
	}

	public Canvas getDestCanvas() {
		return destCanvas;
	}

	public boolean isNewCanvas() {
		return isNewCanvas;
	}

}
