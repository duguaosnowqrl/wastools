/*
 * JavaXYQ Engine 
 * 
 * javaxyq@2008 all rights. 
 * http://www.javaxyq.com
 */

package com.wildbean.wastools.core;

import java.awt.BorderLayout;
import java.util.Vector;

import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.jidesoft.list.DefaultPreviewImageIcon;
import com.jidesoft.list.ImagePreviewList;
import com.jmhxy.animation.WasImage;
import com.jmhxy.encoder.WasDecoder;
import com.jmhxy.encoder.WasFile;
import com.jmhxy.encoder.WdfFile;
import com.jmhxy.util.SeekByteArrayInputStream;

/**
 * WDF 预览面板
 * 
 * @author 龚德伟
 * @history 2008-6-25 龚德伟 新建
 */
public class PreviewPanel extends JPanel {
//TODO 分页功能
    
    private DefaultListModel listModel;

    /**
     * init
     */
    public PreviewPanel(WdfFile file) {
        listModel = new DefaultListModel();
        Vector<WasFile> fileNodes = file.getFileList();
        int iCount = 0;
        for (WasFile wasFile : fileNodes) {
            try {
                byte[] data = file.getFileData(wasFile);
                SeekByteArrayInputStream is = new SeekByteArrayInputStream(data);
                WasImage wasImage = WasDecoder.loadImage(is);
                ImageIcon icon = new ImageIcon(WasTools.createImage(wasImage));
                this.addIcon(icon, String.valueOf(wasFile.id), wasFile.name);
                iCount++;
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (iCount > 50) {
                break;
            }
        }
        this.setLayout(new BorderLayout());
        this.add(new JScrollPane(new ImagePreviewList(listModel)));
    }

    /**
     * add a image icon to this panel
     * 
     * @param icon
     * @param title
     * @param description
     */
    private void addIcon(ImageIcon icon, String title, String description) {
        listModel.addElement(new DefaultPreviewImageIcon(icon, title, description));
    }

}
