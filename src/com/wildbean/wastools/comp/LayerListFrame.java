package com.wildbean.wastools.comp;
import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListModel;

import javax.swing.WindowConstants;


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
public class LayerListFrame extends javax.swing.JFrame {
	private JList layerList;

	/**
	* Auto-generated main method to display this JFrame
	*/
	public static void main(String[] args) {
		LayerListFrame inst = new LayerListFrame();
		inst.setVisible(true);
	}
	
	public LayerListFrame() {
		super();
		initGUI();
		setLocationRelativeTo(null);
	}
	
	private void initGUI() {
		try {
			setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
			this.setTitle("LayerListTest");
			{
				JScrollPane scrollPanel = new JScrollPane();
				getContentPane().add(scrollPanel, BorderLayout.CENTER);
				{
					ListModel listModel = new DefaultComboBoxModel(new String[] { "图层1", "图层2","图层3","图层4" });
					layerList = new JList(listModel);
					layerList.setBackground(new Color(238,238,238));
					layerList.setDragEnabled(true);
					layerList.setCellRenderer(new LayerListCellRenderer());
					scrollPanel.setViewportView(layerList);
				}
				getContentPane().add(new JTextField("test"),BorderLayout.SOUTH
					);
			}
			pack();
			this.setSize(230, 300);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
