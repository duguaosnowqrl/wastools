// FIXME list
//*1.WAS动画帧延时问题
//2.过滤框支持模糊关键字过滤
//*3.选择多个树结点时的预览问题！只预览最后一个动画
//4.画布缩小时显示内容不完整！？左边和上边
//5.Canvas.images 与 wasLayerList绑定
//6.预览后再缩小预览画布的大小时图像缩小了！
package com.wildbean.wastools.core;

import com.formdev.flatlaf.FlatDarculaLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import com.gif4j.GifEncoder;
import com.gif4j.GifFrame;
import com.gif4j.GifImage;
import com.gif4j.quantizer.Quantizer;
import com.jmhxy.animation.WasFrame;
import com.jmhxy.animation.WasImage;
import com.jmhxy.core.SpriteFactory;
import com.jmhxy.encoder.WasDecoder;
import com.jmhxy.encoder.WasFile;
import com.jmhxy.encoder.WdfFile;
import com.jmhxy.util.BrowserLauncher;
import com.jmhxy.util.SeekByteArrayInputStream;
import com.jmhxy.util.Utils;
import com.jmhxy.util.WasFileComparator;
import com.wildbean.wastools.comp.*;

import javax.imageio.stream.ImageOutputStream;
import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.event.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyVetoException;
import java.io.*;
import java.net.URI;
import java.util.Enumeration;
import java.util.List;
import java.util.Vector;

/**
 * This code was edited or generated using CloudGarden's Jigloo SWT/Swing GUI Builder, which is free
 * for non-commercial use. If Jigloo is being used commercially (ie, by a corporation, company or
 * business for any purpose whatever) then you should purchase a license for each developer using
 * Jigloo. Please visit www.cloudgarden.com for details. Use of Jigloo implies acceptance of these
 * licensing terms. A COMMERCIAL LICENSE HAS NOT BEEN PURCHASED FOR THIS MACHINE, SO JIGLOO OR THIS
 * CODE CANNOT BE USED LEGALLY FOR ANY CORPORATE OR COMMERCIAL PURPOSE.
 */
public class WasTools extends javax.swing.JFrame {
    public static final String CMD_LAYER_CUT = "cut layer";

    public static final String CMD_LAYER_PASTE = "paste layer";

    private ImageIcon aboutIcon;

    private class EventHandler implements ActionListener, PropertyChangeListener, InternalFrameListener,
            ListSelectionListener, WindowListener, ContainerListener, DocumentListener,
            TreeSelectionListener, MouseInputListener, KeyListener {
        public void actionPerformed(ActionEvent e) {
            String cmd = e.getActionCommand();
            if (CMD_CLOSE_WDF.equals(cmd)) {
                WdfFile wdf = getSelectedWDF();
                if (wdf != null)
                    removeWdfTree(wdf);
            } else if (CMD_EXPAND_WDF.equals(cmd)) {
                filelistTree.expandPath(getPathForWdf(getSelectedWDF()));
            } else if (CMD_COLLAPSE_WDF.equals(cmd)) {
                filelistTree.collapsePath(getPathForWdf(getSelectedWDF()));
            } else if (CMD_EXPORT_WAS.equals(cmd)) {
                if (previewNode != null) {
                    File file = Utils.showSaveDialog(WasTools.this, "导出WAS文件", Utils.WAS_FILTER);
                    if (file != null) {
                        if (!file.getName().endsWith(".was")) {
                            file = new File(file.getAbsolutePath() + ".was");
                        }
                        WdfFile wdf = getSelectedWDF();
                        try {
                            if (!file.exists())
                                file.createNewFile();
                            FileOutputStream fos = new FileOutputStream(file);
                            fos.write(wdf.getFileData(previewNode));
                            fos.close();
                            setHits("已导出WAS文件:" + file.getAbsolutePath());
                        } catch (IOException ex) {
                            String hits = "导出WAS文件出错:" + ex.getMessage();
                            System.err.println(hits);
                            // ex.printStackTrace();
                            setHits(hits, HitsType.ERROR);
                        }
                    }
                }
            } else if (CMD_EXPORT_WAS_PNG.equals(cmd)) {
                // export all frame of the sprite
                if (curCanvas == null || curCanvas.curImage == null)
                    return;
                if (!(curCanvas.curImage instanceof SpriteCanvasImage)) return;
                WasImage wasImage = (WasImage) curCanvas.curImage.getData();
                int spriteIndex = curCanvas.curImage.getSpriteIndex();
                File file = Utils.showSaveDialog(WasTools.this, "导出精灵为PNG序列", Utils.PNG_FILTER);
                if (file != null) {
                    String prexName = file.getAbsolutePath();
                    String filename;
                    WasFrame frame;
                    int width = wasImage.width;
                    int height = wasImage.height;
                    // width=Math.max(width, );
                    // FIXME:导出时要帧对齐又要保持帧完整?不会因为中心点问题导致导出的帧不完整?

                    BufferedImage tmpImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2d = tmpImage.createGraphics();
                    g2d.setComposite(AlphaComposite.Clear);
                    // 导出当前精灵!一帧一个文件
                    if (curCanvas.isPlaying()) {
                        for (int i = 0; i < wasImage.frameCount; i++) {
                            g2d.fillRect(0, 0, width, height);
                            frame = wasImage.frames[spriteIndex][i];
                            frame.drawCenter(tmpImage.getRaster(), wasImage.xCenter, wasImage.yCenter);
                            filename = prexName + (i + 1) + ".png";
                            Utils.writeImage(tmpImage, new File(filename), "png");
                        }
                    } else {
                        int frameIndex = curCanvas.curImage.getFrameIndex();
                        frame = wasImage.frames[spriteIndex][frameIndex];
                        frame.drawCenter(tmpImage.getRaster(), wasImage.xCenter, wasImage.yCenter);
                        filename = prexName + ".png";
                        Utils.writeImage(tmpImage, new File(filename), "png");
                    }
                    g2d.dispose();
                }
            } else if (CMD_DISTILL_WAS.equals(cmd)) {
                SeekByteArrayInputStream bis = null;
                List<WasFile> filelist = getSelectionWasFiles();
                for (WasFile file : filelist) {
                    // distill files
                    try {
                        bis = new SeekByteArrayInputStream(file.parent.getFileData(file));
                        openWasFile(bis, String.valueOf(file), true);
                        setHits("已提取WAS到新画布: " + file);
                    } catch (Exception ex) {
                        String hits = "解释失败: " + file + " 不是WAS格式?";
                        setHits(hits, HitsType.ERROR);
                        System.err.println(hits);
                        // ex.printStackTrace();
                    }
                }
            } else if (CMD_DISTILL_WAS_CURRENT.equals(cmd)) {
                SeekByteArrayInputStream bis = null;
                List<WasFile> filelist = getSelectionWasFiles();
                for (WasFile file : filelist) {
                    // distill files
                    try {
                        bis = new SeekByteArrayInputStream(file.parent.getFileData(file));
                        openWasFile(bis, String.valueOf(file), false);
                        setHits("已提取WAS到当前画布: " + file);
                    } catch (Exception ex) {
                        String hits = "解释失败: " + file + " 不是WAS格式?";
                        setHits(hits, HitsType.ERROR);
                        System.err.println(hits);
                        // ex.printStackTrace();
                    }
                }
            } else if (CMD_PREVIEW_WDF.equals(cmd)) {
                WdfFile wdfFile = getSelectedWDF();
                PreviewPanel previewPanel = new PreviewPanel(wdfFile);
                newFrame("预览" + wdfFile, previewPanel);
            } else if (CMD_PREVIEW_WAS.equals(cmd)) {
                SeekByteArrayInputStream bis = null;
                clearPreviewCanvas();
                List<WasFile> filelist = getSelectionWasFiles();
                if (filelist == null || filelist.size() == 0)
                    return;
                WasFile file = filelist.get(filelist.size() - 1);
                try {
                    bis = new SeekByteArrayInputStream(file.parent.getFileData(file));
                    previewWAS(bis, file);
                    setHits("预览WAS: " + file);
                } catch (Exception ex) {
                    String hits = "解释失败: " + file + " 不是WAS格式?";
                    setHits(hits, HitsType.ERROR);
                    System.err.println(hits);
                    // ex.printStackTrace();
                }
            } else if (CMD_EXPORT_CANVAS_PNG.equals(cmd)) {
                exportCanvasAsPNG(curCanvas);
            } else if (CMD_EXPORT_CANVAS_GIF.equals(cmd)) {
                exportCanvasAsGIF(curCanvas);
            } else if (CMD_OPEN.equals(cmd)) {
                // judge open way by file type
                File[] selectedFiles = Utils.showOpenDialog(WasTools.this, "打开文件", Utils.SUPPORT_FILTER);
                for (File file : selectedFiles) {
                    try {
                        switch (Utils.getFileType(file)) {
                            case Utils.FILE_TYPE_WAS:
                            case Utils.FILE_TYPE_TCP:
                                openWasFile(new FileInputStream(file), file.getName(), !Utils.isAddToCurrent());
                                break;
                            case Utils.FILE_TYPE_WDF:
                                openWdfFile(file);
                                break;
                            case Utils.FILE_TYPE_JPG:
                            case Utils.FILE_TYPE_PNG:
                            case Utils.FILE_TYPE_GIF:
                            case Utils.FILE_TYPE_BMP:
                                openImage(file, !Utils.isAddToCurrent());
                                break;
                            case Utils.FILE_TYPE_WTC:
                                newCanvasFrame(Canvas.loadFromFile(file));
                                break;
                            default:
                        }
                        setHits("已打开: " + file);
                    } catch (Exception ex) {
                        String hits = "不能打开文件 " + file.getName() + ":" + ex.getMessage();
                        System.err.println(hits);
                        setHits(hits, HitsType.ERROR);
                        // ex.printStackTrace();
                    }
                }
            } else if (CMD_CHANGED_WAS_NAME.equals(cmd)) {
                String alias = wasfileNameField.getText();
                if (!alias.equals(previewNode.name)) {
                    previewNode.name = alias;
                    filelistTree.updateUI();
                }
            } else if (CMD_NEW_CANVAS.equals(cmd)) {
                CanvasPreferences dlg = new CanvasPreferences(WasTools.this);
                dlg.showDialog(null);
                Canvas canvas = dlg.getCanvas();
                if (canvas != null) {
                    newCanvasFrame(canvas);
                }
            } else if (CMD_LOAD_WDF_SETTINGS.equals(cmd)) {
                File[] files = Utils.showOpenDialog(WasTools.this, "打开WDF的注释文件", Utils.iniFilter);
                WdfFile wdf = getSelectedWDF();
                if (files != null && wdf != null) {
                    for (File iniFile : files) {
                        try {
                            wdf.loadIniFile(iniFile);
                        } catch (Exception e1) {
                            e1.printStackTrace();
                            JOptionPane.showMessageDialog(WasTools.this, "加载注释文件: " + iniFile.getName() + " 失败！", "错误",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
                filelistTree.updateUI();
            } else if (CMD_SAVE_WDF_SETTINGS.equals(cmd)) {
                WdfFile wdf = getSelectedWDF();
                File iniFile = Utils.showSaveDialog(WasTools.this, "保存" + wdf.getName() + "的注释文件", Utils.iniFilter);
                if (!iniFile.getName().endsWith(".ini")) {
                    iniFile = new File(iniFile.getAbsolutePath() + ".ini");
                }
                if (iniFile != null && wdf != null) {
                    wdf.saveIniFile(iniFile);
                }
            } else if (CMD_CLEAR_WDF_SETTINGS.equals(cmd)) {
                WdfFile wdf = getSelectedWDF();
                if (wdf != null) {
                    wdf.clearAllMark();
                    filelistTree.updateUI();
                }
            } else if (CMD_LAYER_DELETE.equals(cmd)) {
                int index = layerList.getSelectedIndex();
                Object[] pictures = layerList.getSelectedValues();
                for (Object picture : pictures) {
                    curCanvas.removeImage((CanvasImage) picture);
                    layerListModel.removeElement(picture);
                }
                if (index >= layerListModel.getSize())
                    index = layerListModel.getSize() - 1;
                layerList.setSelectedIndex(index);
            } else if (CMD_CLOSE_ALL_CANVAS.equals(cmd)) {
                JInternalFrame[] frames = desktop.getAllFrames();
                for (JInternalFrame frame : frames) {
                    frame.doDefaultCloseAction();
                }
                updateLayerPanel();
            } else if (CMD_CANVAS_PREFERENCES.equals(cmd)) {
                CanvasPreferences dlg = new CanvasPreferences(WasTools.this);
                dlg.showDialog(curCanvas);
            } else if (CMD_PREVIEW_CANVAS_PREFERENCES.equals(cmd)) {
                CanvasPreferences dlg = new CanvasPreferences(WasTools.this);
                dlg.showDialog(previewCanvas);
            } else if (CMD_GIF_EXPORT_PREFERENCES.equals(cmd)) {
                GifExportPreferences dlg = new GifExportPreferences(WasTools.this, curCanvas);
                dlg.setVisible(true);
            } else if (CMD_HELP.equals(cmd)) {
                try {
                    BrowserLauncher.openURL(System.getProperty("user.dir") + "\\help\\index.htm");
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            } else if (CMD_HOME_PAGE.equals(cmd)) {
                Desktop desktop = Desktop.getDesktop();
                try {
                    desktop.browse(new URI("http://gforge.osdn.net.cn/projects/gameanimation"));
                    // BrowserLauncher.openURL("http://kylixs.blog.sohu.com");
                } catch (Exception e1) {
                    e1.printStackTrace();
                    setHits("打开主页失败！\n请访问以下地址：http://kylixs.blog.sohu.com", HitsType.ERROR);
                }
            } else if (CMD_ABOUT.equals(cmd)) {
                if (aboutIcon == null) {
                    try {
                        aboutIcon = new ImageIcon(Utils.loadJarFile("/com/wildbean/resources/about.png"));
                    } catch (IOException e1) {
                        System.err.println("加载About图片失败");
                        e1.printStackTrace();
                    }
                }
                JOptionPane.showMessageDialog(WasTools.this, "梦幻制图工具系列之\n" + APPLICATION_NAME
                                + "\n\nkylixs(落魄逍遥)\n野豆工作室@2007-2"
                                + "\n\n梦幻制图工具QQ群:9106334\n主页:kylixs.blog.sohu.com\n\n", "关于",
                        JOptionPane.PLAIN_MESSAGE, aboutIcon);
            } else if (CMD_ALIGN_SPRITE.equals(cmd)) {
                if(curCanvas != null){
                    curCanvas.alignImages(Canvas.ALIGN_SPRITE);
                }
            } else if (CMD_ALIGN_LEFT.equals(cmd)) {
                if(curCanvas != null){
                    curCanvas.alignImages(Canvas.ALIGN_LEFT);
                }
            } else if (CMD_ALIGN_HOR_CENTER.equals(cmd)) {
                if(curCanvas != null){
                    curCanvas.alignImages(Canvas.ALIGN_HOR_CENTER);
                }
            } else if (CMD_ALIGN_RIGHT.equals(cmd)) {
                if(curCanvas != null){
                    curCanvas.alignImages(Canvas.ALIGN_RIGHT);
                }
            } else if (CMD_ALIGN_TOP.equals(cmd)) {
                if(curCanvas != null){
                    curCanvas.alignImages(Canvas.ALIGN_TOP);
                }
            } else if (CMD_ALIGN_VER_CENTER.equals(cmd)) {
                if(curCanvas != null){
                    curCanvas.alignImages(Canvas.ALIGN_VER_CENTER);
                }
            } else if (CMD_ALIGN_BOTTOM.equals(cmd)) {
                if(curCanvas != null){
                    curCanvas.alignImages(Canvas.ALIGN_BOTTOM);
                }
            } else if (CMD_AUTO_SELECT.equals(cmd)) {
                if(curCanvas != null){
                    curCanvas.setAutoSelect(btnAutoSelect.isSelected());
                }
            } else if (CMD_SHOW_BOUNDARY.equals(cmd)) {
                if(curCanvas != null){
                    curCanvas.setShowBoundary(btnShowBoundary.isSelected());
                }
            } else if (CMD_SORT_BY_ID.equals(cmd)) {
                WdfFile wdf = getSelectedWDF();
                wdf.sort(WasFileComparator.SORT_ID);
                int index = removeWdfTree(wdf);
                createWdfTree(index, wdf, true);
                filelistTree.updateUI();
            } else if (CMD_SORT_BY_NAME.equals(cmd)) {
                WdfFile wdf = getSelectedWDF();
                wdf.sort(WasFileComparator.SORT_NAME);
                int index = removeWdfTree(wdf);
                createWdfTree(index, wdf, true);
                filelistTree.updateUI();
            } else if (CMD_SORT_BY_SIZE.equals(cmd)) {
                WdfFile wdf = getSelectedWDF();
                wdf.sort(WasFileComparator.SORT_SIZE);
                int index = removeWdfTree(wdf);
                createWdfTree(index, wdf, true);
                filelistTree.updateUI();
            } else if (CMD_LAYER_COPY.equals(cmd)) {
                if (curCanvas != null && curCanvas.curImage != null) {
                    CopyLayerDlg dialog = new CopyLayerDlg(WasTools.this, curCanvas.curImage, getCanvasList());
                    dialog.setVisible(true);
                    if (dialog.isNewCanvas()) {
                        newCanvasFrame(dialog.getDestCanvas());
                    } else {
                        updateLayerPanel();
                    }
                }
            } else if (CMD_VISIBLE_LINKED.equals(cmd)) {
                CanvasImage base = curCanvas.curImage;
                Vector<CanvasImage> images = curCanvas.getImages();
                boolean visible = false;
                for (CanvasImage image : images) {
                    if (image.getLinkedBase() == base && image.isVisible() == visible) {
                        visible = true;
                        break;
                    }
                }
                for (CanvasImage image : images) {
                    if (image.getLinkedBase() == base)
                        image.setVisible(visible);
                }
                base.setVisible(visible);
                updateLayerPanel();
            } else if (CMD_VISIBLE_NON_LINKED.equals(cmd)) {
                CanvasImage base = curCanvas.curImage;
                Vector<CanvasImage> images = curCanvas.getImages();
                boolean visible = false;
                for (CanvasImage image : images) {
                    if (image.getLinkedBase() != base && image.isVisible() == visible) {
                        visible = true;
                        break;
                    }
                }
                for (CanvasImage image : images) {
                    if (image.getLinkedBase() != base && image != base)
                        image.setVisible(visible);
                }
                updateLayerPanel();
            } else if (CMD_VISIBLE_OTHERS.equals(cmd)) {
                Vector<CanvasImage> images = curCanvas.getImages();
                boolean visible = false;
                for (CanvasImage image : images) {
                    if (image.isVisible() == visible) {
                        visible = true;
                        break;
                    }
                }
                for (CanvasImage image : images) {
                    image.setVisible(visible);
                }
                updateLayerPanel();
            } else if (CMD_TEXT.equals(cmd)) {
                TextDlg dlg = new TextDlg(WasTools.this);
                dlg.setVisible(true);
                if (dlg.getText() != null) {
                    TextCanvasImage textImage = new TextCanvasImage(dlg.removeChatPanel());
                    if (curCanvas == null) {
                        newCanvasFrame(new Canvas(textImage));
                    } else {
                        curCanvas.addImage(textImage);
                        updateLayerPanel();
                    }
                }
            } else if (CMD_CLOSE.equals(cmd)) {
                curCanvas = null;
                JInternalFrame frame = desktop.getSelectedFrame();
                if (frame != null)
                    frame.doDefaultCloseAction();
            } else if (CMD_SAVE.equals(cmd)) {
                saveCanvas(curCanvas);
            } else if (CMD_SAVE_AS.equals(cmd)) {
                if (curCanvas != null) {
                    File file = Utils.showSaveDialog(WasTools.this, "保存画布 " + curCanvas.getCanvasName() + " 为", Utils.WTC_FILTER);
                    if (file != null) {
                        if (!file.getName().endsWith(".wtc")) {
                            file = new File(file.getAbsolutePath() + ".wtc");
                        }
                        curCanvas.setDirty(true);
                        curCanvas.save(file);
                    }
                }
            } else if (CMD_SAVE_ALL.equals(cmd)) {
                List<Canvas> list = getCanvasList();
                for (Canvas c : list) {
                    saveCanvas(c);
                }
            } else if (CMD_LAYER_PREFERENCE.equals(cmd)) {
                if (curCanvas != null && curCanvas.curImage != null) {
                    LayerPreferenceDlg dlg = new LayerPreferenceDlg(WasTools.this, curCanvas.curImage);
                    dlg.setVisible(true);
                }
                // } else if (CMD_.equals(cmd)) {
                // TODO add new event

            } else if (CMD_EXIT.equals(cmd)) {
                exit();
            }
        }

        public void changedUpdate(DocumentEvent e) {
            filterTree();
        }

        public void componentAdded(ContainerEvent e) {
            if (e.getChild() instanceof JInternalFrame) {
                JInternalFrame f = (JInternalFrame) e.getChild();
                try {
                    f.setSelected(true);
                } catch (PropertyVetoException ex) {
                    ex.printStackTrace();
                }
            }
        }

        public void componentRemoved(ContainerEvent e) {

        }

        public void insertUpdate(DocumentEvent e) {
            filterTree();
        }

        public void internalFrameActivated(InternalFrameEvent e) {
            updateLayerPanel();
        }

        public void internalFrameClosed(InternalFrameEvent e) {
            updateLayerPanel();
        }

        public void internalFrameClosing(InternalFrameEvent e) {
            CanvasInternalFrame frame = (CanvasInternalFrame) e.getInternalFrame();
            Canvas canvas = frame.getCanvas();
            if (canvas != null && canvas.isDirty()) {
                int returnVal = JOptionPane.showConfirmDialog(getParent(), "画布 " + canvas.getCanvasName()
                        + " 修改后还没保存，\n想要保存吗?", "提示", JOptionPane.YES_NO_CANCEL_OPTION);
                if (returnVal == JOptionPane.YES_OPTION) {
                    saveCanvas(canvas);
                } else if (returnVal == JOptionPane.CANCEL_OPTION) {
                    return;
                }
            }
            frame.dispose();
        }

        public void internalFrameIconified(InternalFrameEvent e) {
            CanvasInternalFrame frame = (CanvasInternalFrame) e.getInternalFrame();
            Canvas canvas = frame.getCanvas();
            canvas.setUpdate(false);
        }

        public void internalFrameDeiconified(InternalFrameEvent e) {
            CanvasInternalFrame frame = (CanvasInternalFrame) e.getInternalFrame();
            Canvas canvas = frame.getCanvas();
            canvas.setUpdate(true);
        }

        public void internalFrameDeactivated(InternalFrameEvent e) {
        }

        public void internalFrameOpened(InternalFrameEvent e) {
        }

        public void keyPressed(KeyEvent e) {
            Object source = e.getSource();
            if (source == filelistTree) {
                if (e.getKeyCode() == KeyEvent.VK_SUBTRACT) {
                    filelistTree.collapsePath(getPathForWdf(getSelectedWDF()));
                }
            }
        }

        public void keyReleased(KeyEvent e) {
            Object source = e.getSource();
            if (source == filelistTree) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    eventHandler.actionPerformed(new ActionEvent(filelistTree, ActionEvent.ACTION_PERFORMED,
                            CMD_DISTILL_WAS_CURRENT));
                    filelistTree.requestFocus();
                }
            }
        }

        public void keyTyped(KeyEvent e) {
        }

        public void mouseClicked(MouseEvent e) {
            Object source = e.getSource();
            if (source == filelistTree) {
                if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1) {
                    eventHandler.actionPerformed(new ActionEvent(filelistTree, ActionEvent.ACTION_PERFORMED,
                            CMD_DISTILL_WAS_CURRENT));
                }

            } else if (source == desktop) {
                // FIXME 鼠标+热键
                if (e.getClickCount() != 2 || e.getButton() != MouseEvent.BUTTON1)
                    return;
                if ((e.getModifiersEx() & KeyEvent.CTRL_DOWN_MASK) == KeyEvent.CTRL_DOWN_MASK) {
                    // ctrl+double-click
                    // newFileMenuItem.doClick();
                } else if ((e.getModifiersEx() & KeyEvent.SHIFT_DOWN_MASK) == KeyEvent.SHIFT_DOWN_MASK) {
                    // openCanvasFileMenuItem.doClick();
                } else {
                    // openFileMenuItem.doClick();
                }
            }
        }

        public void mouseDragged(MouseEvent e) {
        }

        public void mouseEntered(MouseEvent e) {
        }

        public void mouseExited(MouseEvent e) {
        }

        public void mouseMoved(MouseEvent e) {
        }

        public void mousePressed(MouseEvent e) {
            Object source = e.getSource();
            if (source == filelistTree) {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    TreePath path = filelistTree.getPathForLocation(e.getX(), e.getY());
                    TreePath[] paths = filelistTree.getSelectionPaths();
                    if (path != null && paths != null) {
                        for (TreePath p : paths) {
                            if (p == path)
                                return;
                        }
                    }
                    filelistTree.setSelectionPath(path);
                }
            } else if (source == layerList) {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    int index = layerList.locationToIndex(e.getPoint());
                    if (index != -1) {
                        Rectangle rect = layerList.getCellBounds(index, index);
                        if (e.getY() > rect.y + rect.height)
                            return;
                        layerList.setSelectedIndex(index);
                        layerList.setLastSelectedItem(layerList.getSelectedValue());
                    }
                }
            }
        }

        public void mouseReleased(MouseEvent e) {
            // Object source = e.getSource();
            // if(source==) {
            //
            // }else if(source==) {
            //
            // }
        }

        public void propertyChange(PropertyChangeEvent evt) {
            String cmd = evt.getPropertyName();
            if (Canvas.LAYER_SELECTED.equals(cmd)) {
                layerList.setSelectedValue(evt.getNewValue(), true);
                layerList.setLastSelectedItem(evt.getNewValue());
            } else if (Canvas.CANVAS_DATA_CHANGED.equals(cmd)) {
                updateLayerPanel();
                // System.out.println("canvas changed");
            }
        }

        public void removeUpdate(DocumentEvent e) {
            filterTree();
        }

        public void valueChanged(ListSelectionEvent evt) {
            CanvasImage image = (CanvasImage) layerList.getSelectedValue();
            if (image != null) {
                if (image != curCanvas.curImage) {
                    curCanvas.setCurrentImage(image);
                }
                layerInfoText.setText(image.getInfo());
            } else {
                layerInfoText.setText(null);
            }
        }

        public void valueChanged(TreeSelectionEvent e) {
            eventHandler.actionPerformed(new ActionEvent(filelistTree, ActionEvent.ACTION_PERFORMED,
                    CMD_PREVIEW_WAS));
        }

        public void windowActivated(WindowEvent e) {
        }

        public void windowClosed(WindowEvent e) {
        }

        public void windowClosing(WindowEvent e) {
            exit();
        }

        public void windowDeactivated(WindowEvent e) {
        }

        public void windowDeiconified(WindowEvent e) {
        }

        public void windowIconified(WindowEvent e) {
        }

        public void windowOpened(WindowEvent e) {
        }
    }

    private enum HitsType {
        ERROR, INFORMATION, QUESTION, WARNING
    }

    class LayerListTransferHandler extends TransferHandler {
        /**
         *
         */
        private static final long serialVersionUID = 1L;

        @Override
        public boolean canImport(JComponent comp, DataFlavor[] transferFlavors) {
            if (!(comp instanceof JList)) {
                return false;
            }
            for (DataFlavor flavor : transferFlavors) {
                if (delfaultFlavor.equals(flavor))
                    return true;
            }
            return false;
        }

        @Override
        protected Transferable createTransferable(JComponent c) {
            if (c instanceof JList) {
                JList list = (JList) c;
                Object[] items = list.getSelectedValues();
                return new ListTransferable(items);
            }
            return null;
        }

        public int getSourceActions(JComponent c) {
            return MOVE;
        }

        @Override
        public boolean importData(JComponent comp, Transferable t) {
            try {
                JList.DropLocation dropLocation = layerList.getDropLocation();
                int insertIndex = dropLocation.getIndex();
                Object[] items = (Object[]) t.getTransferData(delfaultFlavor);
                for (int i = 0; i < items.length; i++) {
                    int index = layerListModel.indexOf(items[i]);
                    if (index < insertIndex)
                        insertIndex--;
                    layerListModel.remove(index);
                }
                for (int i = items.length - 1; i >= 0; i--) {
                    layerListModel.insertElementAt(items[i], insertIndex);
                }
                layerList.setSelectionInterval(insertIndex, insertIndex + items.length - 1);
                // rebuild canvas's image list
                curCanvas.getImages().clear();
                int size = layerListModel.size();
                for (int i = 0; i < size; i++) {
                    curCanvas.getImages().add((CanvasImage) layerListModel.elementAt(i));
                }
                return true;
            } catch (Exception e) {
                // handle exception
            }
            return false;
        }
    }

    class ListTransferable implements Transferable {
        Object[] items;

        public ListTransferable(Object[] items) {
            this.items = items;
        }

        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException, IOException {
            // simply return the data
            return items;
        }

        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{delfaultFlavor};
        }

        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return delfaultFlavor.equals(flavor);
        }

    }

    class PreviewCanvas extends Canvas {

        private static final long serialVersionUID = 1L;

        public PreviewCanvas(int width, int height) {
            super(width, height);
            setBorder(null);
            setAutoZoom(true);
        }

        public void setImage(CanvasImage image) {
            // FIXME preview image zoom
            this.curImage = image;
            getImages().removeAllElements();
            if (curImage != null) {
                getImages().add(curImage);
                int width = Math.max(getWidth(), curImage.getWidth());
                int height = Math.max(getHeight(), curImage.getHeight());
                setCanvasSize(width, height, true);
                int x = (width - curImage.getWidth()) / 2;
                int y = (height - curImage.getHeight()) / 2;
                if (x < 0)
                    x = 0;
                if (y < 0)
                    y = 0;
                curImage.setLocation(x, y);
                setVisible(true);
            } else {
                setVisible(false);
            }
        }

    }

    private class WasFilterTreeModel extends FilterTreeModel {

        private static final long serialVersionUID = 1L;

        public WasFilterTreeModel(TreeNode root, TreeFilter filter) {
            super(root, filter);
        }

        public void valueForPathChanged(TreePath path, Object newValue) {
            DefaultMutableTreeNode aNode = (DefaultMutableTreeNode) path.getLastPathComponent();
            try {
                WasFile fnode = (WasFile) aNode.getUserObject();
                fnode.name = newValue.toString();
                // change the userObject's name,not userObject!!
                nodeChanged(aNode);
            } catch (Exception e) {
            }
        }
    }

    private static final String APPLICATION_NAME = "Was Tools beta 2.1";

    private static final String CMD_ABOUT = "about message";

    private static final String CMD_PREVIEW_WDF = "wdf content preview";

    private static final String CMD_ALIGN_BOTTOM = "align to bottom";

    private static final String CMD_ALIGN_HOR_CENTER = "align to hor center";

    private static final String CMD_ALIGN_LEFT = "align to left";

    private static final String CMD_ALIGN_RIGHT = "align to right";

    private static final String CMD_ALIGN_SPRITE = "align to sprite center";

    private static final String CMD_ALIGN_TOP = "align to top";

    private static final String CMD_ALIGN_VER_CENTER = "align to ver center";

    private static final String CMD_AUTO_SELECT = "auto select layer";

    private static final String CMD_CANVAS_PREFERENCES = "canvas preferences";

    private static final String CMD_CHANGED_WAS_NAME = "changed was name";

    private static final String CMD_CLEAR_WDF_SETTINGS = "clear wdf settings";

    private static final String CMD_CLOSE_ALL_CANVAS = "close all was animations";

    private static final String CMD_LAYER_DELETE = "Delete seleted CanvasImage";

    private static final String CMD_CLOSE_WDF = "close wdf";

    private static final String CMD_COLLAPSE_WDF = "collapse wdf";

    private static final String CMD_LAYER_COPY = "copy current layer";

    private static final String CMD_DISTILL_WAS = "distill was from wdf";

    private static final String CMD_DISTILL_WAS_CURRENT = "distill was & add to current canvas";

    private static final String CMD_EXIT = "exit applicatin";

    private static final String CMD_EXPAND_WDF = "expand wdf";

    private static final String CMD_EXPORT_CANVAS_GIF = "export canvas as a gif";

    private static final String CMD_EXPORT_CANVAS_PNG = "export canvas as pngs";

    private static final String CMD_EXPORT_WAS = "export was";

    private static final String CMD_EXPORT_WAS_PNG = "export was as png";

    private static final String CMD_GIF_EXPORT_PREFERENCES = "gif export preferences";

    private static final String CMD_HELP = "help message";

    private static final String CMD_HOME_PAGE = "visit home page";

    private static final String CMD_LOAD_WDF_SETTINGS = "load wdf settings";

    private static final String CMD_NEW_CANVAS = "new canvas";

    private static final String CMD_OPEN = "open files";

    private static final String CMD_PREVIEW_CANVAS_PREFERENCES = "preview canvas preferences";

    private static final String CMD_PREVIEW_WAS = "preview was";

    private static final String CMD_SAVE_WDF_SETTINGS = "save wdf settings";

    private static final String CMD_SHOW_BOUNDARY = "whether show the selected layer's boundary";

    private static final String CMD_SORT_BY_ID = "sort by id";

    private static final String CMD_SORT_BY_NAME = "sort by name";

    private static final String CMD_SORT_BY_SIZE = "sort by size";

    private static final String CMD_VISIBLE_LINKED = "visible of all linked layers";

    private static final String CMD_VISIBLE_NON_LINKED = "visible of all non-linked layers";

    private static final String CMD_VISIBLE_OTHERS = "visible of other layers";

    private static final DataFlavor delfaultFlavor = new DataFlavor(java.util.List.class, "List");

    /** normal interval between two frames */
    public static final int FRAME_INTERVAL = 100;

    private static final String PROPERTY_AUTO_SELECT = "AutoSelect";

    private static final String PROPERTY_SHOW_BOUNDARY = "ShowBoundary";
    ;;

    private static final long serialVersionUID = 1L;

    private static final String SETTINGS_FILENAME = "Was Tools.ini";

    private static final String CMD_TEXT = "create plain/mhxy text";

    private static final String CMD_CLOSE = "close current canvas";

    private static final String CMD_SAVE = "save current canvas to file";

    private static final String CMD_SAVE_AS = "save as";

    private static final String CMD_SAVE_ALL = "save all";

    private static final String CMD_LAYER_PREFERENCE = "layer settings";

    /**
     * Auto-generated main method to display this JFrame
     */
    public static void main(String[] args) {
        // System.getProperties().list(System.out);
        // 参数启动!!直接打开WDF和WAS
        //Lm.verifyLicense("Onseven Software AB", "DbVisualizer", ":yLk79NF.NhixitY0obolwn9q:lDRTX1");

        //启动UI美化插件
        FlatLightLaf.setup();

        Utils.iniGlobalFont();
        WasTools inst = new WasTools();
        inst.setVisible(true);
        if (args != null && args.length > 0) {
            try {
                if (args[0].endsWith(".wdf") || args[0].endsWith(".WDF")) {
                    inst.openWdfFile(new File(args[0]));
                    inst.filelistTree.updateUI();
                } else if (args[0].endsWith(".was") || args[0].endsWith(".WAS")) {
                    inst.openWasFile(new FileInputStream(args[0]), args[0], true);
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(inst, "打开文件失败:" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void saveImageArrayAsAnimatedGif(BufferedImage[] images, File fileToSave)
            throws IOException {
        // create new GifImage instance
        GifImage gifImage = new GifImage();
        // set default delay between gif frames
        gifImage.setDefaultDelay(100);
        // add comment to gif image
        gifImage.addComment("Animated GIF image example");
        // add images wrapped by GifFrame
        for (int i = 0; i < images.length; i++)
            gifImage.addGifFrame(new GifFrame(images[i]));
        // save animated gif image
        GifEncoder.encode(gifImage, fileToSave);
    }

    /**
     * 导出画布为GIF动画
     *
     * @param canvas
     */
    private void exportCanvasAsGIF(Canvas canvas) {
        // FIXME export GIF!
        ImageOutputStream imgOut = null;
        try {
            File file = Utils.showSaveDialog(WasTools.this, "请输入GIF名字", Utils.GIF_FILTER);
            if (!file.getName().endsWith(".gif")) {
                file = new File(file.getAbsolutePath() + ".gif");
            }
            int count = curCanvas.getTotalDelay();
            int width = curCanvas.getCanvasWidth();
            int height = curCanvas.getCanvasHeight();
            // gif4j
            Quantizer.setDefaultMode(Quantizer.MEMORY_NORMAL_OPTIMIZED_DITHER);
            // create new GifImage instance
            GifImage gifImage = new GifImage();
            // set default delay between gif frames
            gifImage.setDefaultDelay(10);
            gifImage.setLoopNumber(0);
            // add comment to gif image
            gifImage.addComment("Export By WasTools");
            // add images wrapped by GifFrame
            curCanvas.firstFrame();
            for (int i = 0; i < count; i++) {
                curCanvas.paintCanvas();

                GifFrame frame = new GifFrame(curCanvas.bufImg);
                gifImage.addGifFrame(frame);
                curCanvas.nextFrame();
            }
            // save animated gif image
            GifEncoder.encode(gifImage, file);

        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (imgOut != null)
                    imgOut.close();
            } catch (IOException ex) {
                // ex.printStackTrace();
            }
            curCanvas.play();
        }
    }

    /**
     * 导出画布为PNG图片
     *
     * @param canvas 要导出的画布
     */
    private void exportCanvasAsPNG(Canvas canvas) {
        // export some frames of current canvas
        if (canvas != null) {
            File file = Utils.showSaveDialog(WasTools.this, "导出画布为PNG", Utils.PNG_FILTER);
            if (file != null) {
                String prexName = file.getAbsolutePath();
                String filename;
                canvas.setExport(true);
                if (canvas.isPlaying()) {
                    int minFrameCount = canvas.getTotalDelay();
                    canvas.firstFrame();
                    for (int i = 0; i < minFrameCount; i++) {
                        canvas.paintCanvas();
                        filename = prexName + (i + 1) + ".png";
                        Utils.writeImage(canvas.bufImg, new File(filename), "png");
                        canvas.nextFrame();
                    }
                    canvas.play();
                } else {
                    filename = prexName + ".png";
                    // repaint transparent background!!
                    canvas.paintCanvas();
                    Utils.writeImage(canvas.bufImg, new File(filename), "png");
                }
                canvas.setExport(false);
            }
        }
    }

    private void saveCanvas(Canvas canvas) {
        if (canvas != null) {
            if (canvas.getFilename() == null) {
                File file = Utils.showSaveDialog(WasTools.this, "保存画布 " + canvas.getCanvasName(), Utils.WTC_FILTER, canvas.getCanvasName());
                if (file != null) {
                    if (!file.getName().endsWith(".wtc")) {
                        file = new File(file.getAbsolutePath() + ".wtc");
                    }
                    canvas.setFilename(file);
                }
            }
            canvas.save();
        }
    }

    /**
     * 获取当前画布列表
     *
     * @return
     */
    private List<Canvas> getCanvasList() {
        JInternalFrame[] frames = desktop.getAllFrames();
        List<Canvas> canvasList = new Vector<Canvas>();
        CanvasInternalFrame canvasFrame;
        for (int i = 0; i < frames.length; i++) {
            canvasFrame = (CanvasInternalFrame) frames[i];
            canvasList.add(canvasFrame.getCanvas());
        }
        return canvasList;
    }

    private JButton btnAlignBottom;

    private JButton btnAlignHorCenter;

    private JButton btnAlignLeft;

    private JButton btnAlignRight;

    private JButton btnAlignSprite;

    private JButton btnAlignTop;

    private JButton btnAlignVerCenter;

    private JCheckBox btnAutoSelect;

    private JCheckBox btnShowBoundary;

    private JPopupMenu canvasPopupMenu;
    private Canvas curCanvas;
    private JDesktopPane desktop;
    /**
     * 总事件处理函数
     */
    private EventHandler eventHandler = new EventHandler();
    private JPopupMenu filelistPopupMenu;
    private JTree filelistTree;
    private DefaultMutableTreeNode filelistTreeRoot;
    private StringFilter filter = new StringFilter();
    private WasFilterTreeModel filterModel;
    private JTextField filterTextField;
    private JLabel hitsLabel;

    private LayerListTransferHandler layerListTransferHandler = new LayerListTransferHandler();

    private JPopupMenu layerPopupMenu;

    private JSplitPane listPanel;

    private JMenuBar mainMenuBar;

    /** WDF预览使用的画布 */
    private PreviewCanvas previewCanvas;

    private JPopupMenu previewCcanvasPopupMenu;

    private WasFile previewNode;

    private JToolBar toolBar;
    private JPanel toolPanel;

    private JTextField wasfileNameField;

    private JTextArea layerInfoText;

    private EditableList layerList;

    private DefaultListModel layerListModel;

    private JScrollPane layerListPanel;

    public WasTools() {
        super();
        layerListModel = new DefaultListModel();
        initGUI();
        addWindowListener(eventHandler);
        Utils.loadSettings(SETTINGS_FILENAME);
        btnAutoSelect.setSelected(Utils.getPropertyAsBoolean(PROPERTY_AUTO_SELECT));
        btnShowBoundary.setSelected(Utils.getPropertyAsBoolean(PROPERTY_SHOW_BOUNDARY));
    }

    private void clearPreviewCanvas() {
        wasfileNameField.setText("");
        previewCanvas.setImage(null);
        previewNode = null;
    }

    /**
     * 生成WDF对应的树结点
     *
     * @param index
     * @param wdf
     * @param expanded
     */
    private void createWdfTree(int index, WdfFile wdf, boolean expanded) {
        DefaultMutableTreeNode newChild = new DefaultMutableTreeNode(wdf);
        Vector<WasFile> list = wdf.getFileList();
        for (WasFile fnode : list) {
            DefaultMutableTreeNode node = new DefaultMutableTreeNode(fnode);
            newChild.add(node);
        }
        if (index != -1)
            filelistTreeRoot.insert(newChild, index);
        else
            filelistTreeRoot.add(newChild);
        if (expanded) {
            filelistTree.expandPath(new TreePath(filterModel.getPathToRoot(newChild)));
        }
    }

    /**
     * 程序退出
     */
    private void exit() {
        eventHandler.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, CMD_CLOSE_ALL_CANVAS));
        JInternalFrame[] frames = desktop.getAllFrames();
        if (frames == null || frames.length == 0) {
            Utils.setProperty(PROPERTY_AUTO_SELECT, Boolean.toString(btnAutoSelect.isSelected()));
            Utils.setProperty(PROPERTY_SHOW_BOUNDARY, Boolean.toString(btnShowBoundary.isSelected()));
            Utils.saveSettings("Was Tools Settings", SETTINGS_FILENAME);
            System.exit(0);
        }
    }

    // If expand is true, expands all nodes in the tree.
    // Otherwise, collapses all nodes in the tree.
    private void expandAll(JTree tree, boolean expand) {
        TreeNode root = (TreeNode) tree.getModel().getRoot();

        // Traverse tree from root
        expandAll(tree, new TreePath(root), expand);
    }

    private void expandAll(JTree tree, TreePath parent, boolean expand) {
        // Traverse children
        TreeNode node = (TreeNode) parent.getLastPathComponent();
        if (node.getChildCount() >= 0) {
            for (Enumeration e = node.children(); e.hasMoreElements(); ) {
                TreeNode n = (TreeNode) e.nextElement();
                TreePath path = parent.pathByAddingChild(n);
                expandAll(tree, path, expand);
            }
        }

        // Expansion or collapse must be done bottom-up
        if (expand) {
            tree.expandPath(parent);
        } else {
            tree.collapsePath(parent);
        }
    }

    /**
     * 过滤动作
     */
    private void filterTree() {
        // FIXME 优化过虑函数
        filterModel.setIncluded(filterTextField.getText());
        expandAll(filelistTree, true);
        // Visit all children
        TreeNode root = filelistTreeRoot;
        DefaultTreeModel model = filterModel;
        if (root.getChildCount() >= 0) {
            for (Enumeration e = root.children(); e.hasMoreElements(); ) {
                TreeNode n = (TreeNode) e.nextElement();
                if (model.getChildCount(n) > 0) {
                    TreeNode aNode = (TreeNode) model.getChild(n, 0);
                    TreePath path = new TreePath(model.getPathToRoot(aNode));
                    filelistTree.setSelectionPath(path);
                    break;
                }
            }
        }
    }

    /**
     * 画布菜单
     */
    private JPopupMenu getCanvasPopMenu() {
        if (canvasPopupMenu == null) {
            canvasPopupMenu = new JPopupMenu();
            {
                JMenuItem menuItem = new JMenuItem("属性");
                menuItem.setActionCommand(CMD_CANVAS_PREFERENCES);
                menuItem.addActionListener(eventHandler);
                canvasPopupMenu.add(menuItem);
            }
        }
        return canvasPopupMenu;
    }

    private JSplitPane getLayerPanel() {
        JSplitPane wasSplitPanel = new JSplitPane();
        wasSplitPanel.setOneTouchExpandable(true);
        {
            toolPanel = new JPanel();
            wasSplitPanel.add(toolPanel, JSplitPane.RIGHT);
            BorderLayout jPanel1Layout = new BorderLayout();
            toolPanel.setLayout(jPanel1Layout);
            toolPanel.setPreferredSize(new java.awt.Dimension(150, 10));
            // toolPanel.setMinimumSize(new Dimension(150,200));
            toolPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(2, 1, 2, 2),
                    BorderFactory.createEtchedBorder(BevelBorder.LOWERED)));
            {
                JScrollPane wasInfoPanel = new JScrollPane();
                toolPanel.add(wasInfoPanel, BorderLayout.NORTH);
                wasInfoPanel.setPreferredSize(new java.awt.Dimension(10, 120));
                wasInfoPanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
                {
                    layerInfoText = new JTextArea();
                    wasInfoPanel.setViewportView(layerInfoText);
                    layerInfoText.setEditable(false);
                    layerInfoText.setBackground(new java.awt.Color(238, 238, 238));
                }
            }
            {
                layerListPanel = new JScrollPane();
                toolPanel.add(layerListPanel, BorderLayout.CENTER);
                // wasLayerPanel.setBorder(null);
                layerListPanel.setMinimumSize(new Dimension(150, 100));
                layerListPanel.setBackground(new java.awt.Color(255, 255, 255));
                {
                    layerList = new EditableList(layerListModel);
                    layerList.setFont(Utils.DEFAULT_FONT);
                    // wasLayerList.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    layerList.setTransferHandler(layerListTransferHandler);
                    layerList.setDragEnabled(true);
                    layerList.setDropMode(DropMode.INSERT);
                    layerList.addMouseListener(eventHandler);
                    layerList.addListSelectionListener(eventHandler);
                    layerList.setCellRenderer(new LayerListCellRenderer());
                    layerList.setCellEditor(new LayerListCellEditor());
                    layerList.setFixedCellHeight(26);
                    layerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                    layerList.setComponentPopupMenu(getLayerPopupMenu());
                    layerListPanel.setViewportView(layerList);
                }
            }
        }
        {
            desktop = new JDesktopPane();
            desktop.setBackground(Color.GRAY);
            desktop.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
            desktop.addMouseListener(eventHandler);
            desktop.addContainerListener(eventHandler);
            JPanel desktopPanel = new JPanel(new BorderLayout());
            desktopPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0),
                    BorderFactory.createEtchedBorder(BevelBorder.LOWERED)));
            desktopPanel.add(desktop);
            wasSplitPanel.add(desktopPanel, JSplitPane.LEFT);
        }
        wasSplitPanel.setResizeWeight(1.0);
        wasSplitPanel.setBorder(null);
        wasSplitPanel.setDividerSize(6);
        return wasSplitPanel;
    }

    /**
     * 初始化图层面板的右键菜单
     */
    private JPopupMenu getLayerPopupMenu() {
        if (layerPopupMenu == null) {
            layerPopupMenu = new JPopupMenu();
            {
                final JMenuItem menuItem = new JMenuItem();
                layerPopupMenu.add(menuItem);
                menuItem.setText("复制图层");
                menuItem.setActionCommand(CMD_LAYER_COPY);
                menuItem.addActionListener(eventHandler);
            }
            {
                final JMenuItem menuItem = new JMenuItem();
                layerPopupMenu.add(menuItem);
                menuItem.setText("删除图层");
                menuItem.setActionCommand(CMD_LAYER_DELETE);
                menuItem.addActionListener(eventHandler);
            }
            layerPopupMenu.addSeparator();
            {
                JMenuItem item = new JMenuItem("显示/隐藏 链接图层");
                item.setActionCommand(CMD_VISIBLE_LINKED);
                item.addActionListener(eventHandler);
                layerPopupMenu.add(item);
            }
            {
                JMenuItem item = new JMenuItem("显示/隐藏 未链接图层");
                item.setActionCommand(CMD_VISIBLE_NON_LINKED);
                item.addActionListener(eventHandler);
                layerPopupMenu.add(item);
            }
            {
                JMenuItem item = new JMenuItem("显示/隐藏 所有其它图层");
                item.setActionCommand(CMD_VISIBLE_OTHERS);
                item.addActionListener(eventHandler);
                layerPopupMenu.add(item);
            }
            layerPopupMenu.addSeparator();
            {
                JMenuItem propertyMenuItem = new JMenuItem();
                layerPopupMenu.add(propertyMenuItem);
                propertyMenuItem.setText("图层属性");
                propertyMenuItem.setActionCommand(CMD_LAYER_PREFERENCE);
                propertyMenuItem.addActionListener(eventHandler);
            }
        }
        return layerPopupMenu;
    }

    /**
     * 初始化主菜单
     */
    private JMenuBar getMainMenuBar() {
        if (mainMenuBar == null) {
            mainMenuBar = new JMenuBar();
            {
                JMenu fileMenu = new JMenu();
                mainMenuBar.add(fileMenu);
                fileMenu.setText("文件");
                {
                    JMenuItem newMenuItem = new JMenuItem();
                    fileMenu.add(newMenuItem);
                    newMenuItem.setText("新建(N)...");
                    newMenuItem.setMnemonic('N');
                    newMenuItem.setAccelerator(KeyStroke.getKeyStroke('N', KeyEvent.CTRL_DOWN_MASK));
                    newMenuItem.setActionCommand(CMD_NEW_CANVAS);
                    newMenuItem.addActionListener(eventHandler);
                }
                {
                    JMenuItem openMenuItem = new JMenuItem();
                    fileMenu.add(openMenuItem);
                    openMenuItem.setText("打开(O)...");
                    openMenuItem.setMnemonic('O');
                    openMenuItem.setAccelerator(KeyStroke.getKeyStroke('O', KeyEvent.CTRL_DOWN_MASK));
                    openMenuItem.setActionCommand(CMD_OPEN);
                    openMenuItem.addActionListener(eventHandler);
                }
                {
                    JSeparator jSeparator1 = new JSeparator();
                    fileMenu.add(jSeparator1);
                }
                {
                    JMenuItem menuItem = new JMenuItem();
                    fileMenu.add(menuItem);
                    menuItem.setText("关闭");
                    menuItem.setActionCommand(CMD_CLOSE);
                    menuItem.addActionListener(eventHandler);
                }
                {
                    JMenuItem closeAllFileMenuItem = new JMenuItem();
                    fileMenu.add(closeAllFileMenuItem);
                    closeAllFileMenuItem.setText("关闭全部");
                    closeAllFileMenuItem.setActionCommand(CMD_CLOSE_ALL_CANVAS);
                    closeAllFileMenuItem.addActionListener(eventHandler);
                }
                fileMenu.addSeparator();
                {
                    JMenuItem menuItem = new JMenuItem();
                    fileMenu.add(menuItem);
                    menuItem.setText("保存(S)...");
                    menuItem.setMnemonic('S');
                    menuItem.setAccelerator(KeyStroke.getKeyStroke('S', KeyEvent.CTRL_DOWN_MASK));
                    menuItem.setActionCommand(CMD_SAVE);
                    menuItem.addActionListener(eventHandler);
                }
                {
                    JMenuItem menuItem = new JMenuItem();
                    fileMenu.add(menuItem);
                    menuItem.setText("另存为(A)...");
                    menuItem.setMnemonic('A');
                    menuItem.setActionCommand(CMD_SAVE_AS);
                    menuItem.addActionListener(eventHandler);
                }
                {
                    JMenuItem menuItem = new JMenuItem();
                    fileMenu.add(menuItem);
                    menuItem.setText("保存全部...");
                    menuItem.setAccelerator(KeyStroke.getKeyStroke('S', KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
                    menuItem.setActionCommand(CMD_SAVE_ALL);
                    menuItem.addActionListener(eventHandler);
                }
                fileMenu.addSeparator();
                {
                    JMenuItem loadIniFileMenuItem = new JMenuItem();
                    fileMenu.add(loadIniFileMenuItem);
                    loadIniFileMenuItem.setText("加载注释文件");
                    loadIniFileMenuItem.setActionCommand(CMD_LOAD_WDF_SETTINGS);
                    loadIniFileMenuItem.addActionListener(eventHandler);

                }
                {
                    JMenuItem saveIniFileMenuItem = new JMenuItem();
                    fileMenu.add(saveIniFileMenuItem);
                    saveIniFileMenuItem.setText("保存注释文件");
                    saveIniFileMenuItem.setActionCommand(CMD_SAVE_WDF_SETTINGS);
                    saveIniFileMenuItem.addActionListener(eventHandler);
                }
                {
                    JMenuItem menuItem = new JMenuItem();
                    fileMenu.add(menuItem);
                    menuItem.setText("清除注释标记");
                    menuItem.setActionCommand(CMD_CLEAR_WDF_SETTINGS);
                    menuItem.addActionListener(eventHandler);
                }
                fileMenu.addSeparator();
                {
                    JMenuItem menuItem = new JMenuItem();
                    fileMenu.add(menuItem);
                    menuItem.setText("导出精灵为WAS...");
                    menuItem.setActionCommand(CMD_EXPORT_WAS);
                    menuItem.addActionListener(eventHandler);
                }
                {
                    JMenuItem exportMenuItem = new JMenuItem();
                    fileMenu.add(exportMenuItem);
                    exportMenuItem.setText("导出精灵为PNG...");
                    exportMenuItem.setActionCommand(CMD_EXPORT_WAS_PNG);
                    exportMenuItem.setAccelerator(KeyStroke.getKeyStroke('I', KeyEvent.CTRL_DOWN_MASK));
                    exportMenuItem.addActionListener(eventHandler);
                }
                fileMenu.addSeparator();
                {
                    JMenuItem menuItem = new JMenuItem("导出画布为PNG...");
                    fileMenu.add(menuItem);
                    menuItem.setActionCommand(CMD_EXPORT_CANVAS_PNG);
                    menuItem.addActionListener(eventHandler);
                }
                {
                    JMenuItem exportGifMenuItem = new JMenuItem();
                    fileMenu.add(exportGifMenuItem);
                    exportGifMenuItem.setText("导出画布为GIF...");
                    exportGifMenuItem.setActionCommand(CMD_EXPORT_CANVAS_GIF);
                    exportGifMenuItem.addActionListener(eventHandler);
                }
                {
                    JSeparator jSeparator2 = new JSeparator();
                    fileMenu.add(jSeparator2);
                }
                {
                    JMenuItem exitMenuItem = new JMenuItem();
                    fileMenu.add(exitMenuItem);
                    exitMenuItem.setText("退出");
                    exitMenuItem.setActionCommand(CMD_EXIT);
                    exitMenuItem.addActionListener(eventHandler);
                }
                {
                    JMenu LayerMenu = new JMenu();
                    mainMenuBar.add(LayerMenu);
                    LayerMenu.setText("图层");
                    {
                        JMenuItem menuItem = new JMenuItem();
                        LayerMenu.add(menuItem);
                        menuItem.setText("剪切图层");
                        menuItem.setActionCommand(CMD_LAYER_CUT);
                        menuItem.addActionListener(eventHandler);
                        menuItem.setAccelerator(KeyStroke.getKeyStroke('X', KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
                        menuItem.setEnabled(false);
                    }
                    {
                        JMenuItem copyMenuItem = new JMenuItem();
                        LayerMenu.add(copyMenuItem);
                        copyMenuItem.setText("复制图层");
                        copyMenuItem.setActionCommand(CMD_LAYER_COPY);
                        copyMenuItem.addActionListener(eventHandler);
                        copyMenuItem.setAccelerator(KeyStroke.getKeyStroke('C', KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
                    }
                    {
                        JMenuItem pasteMenuItem = new JMenuItem();
                        LayerMenu.add(pasteMenuItem);
                        pasteMenuItem.setText("粘贴图层");
                        pasteMenuItem.setActionCommand(CMD_LAYER_PASTE);
                        pasteMenuItem.addActionListener(eventHandler);
                        ;
                        pasteMenuItem.setAccelerator(KeyStroke.getKeyStroke('V', KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
                        pasteMenuItem.setEnabled(false);
                    }
                    LayerMenu.addSeparator();
                    {
                        JMenuItem deleteMenuItem = new JMenuItem();
                        LayerMenu.add(deleteMenuItem);
                        deleteMenuItem.setText("删除图层");
                        deleteMenuItem.setActionCommand(CMD_LAYER_DELETE);
                        deleteMenuItem.addActionListener(eventHandler);
                        deleteMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
                    }
                    LayerMenu.addSeparator();
                    {
                        JMenuItem propertyMenuItem = new JMenuItem();
                        LayerMenu.add(propertyMenuItem);
                        propertyMenuItem.setText("图层属性");
                        propertyMenuItem.setActionCommand(CMD_LAYER_PREFERENCE);
                        propertyMenuItem.addActionListener(eventHandler);
                    }
                }
                {
                    JMenu insertMenu = new JMenu();
                    mainMenuBar.add(insertMenu);
                    insertMenu.setText("工具");
                    {
                        JMenuItem previewMenuItem = new JMenuItem();
                        insertMenu.add(previewMenuItem);
                        previewMenuItem.setText("预览WDF");
                        previewMenuItem.setAccelerator(KeyStroke.getKeyStroke('P', KeyEvent.CTRL_DOWN_MASK));
                        previewMenuItem.setActionCommand(CMD_PREVIEW_WDF);
                        previewMenuItem.addActionListener(eventHandler);
                    }
                    {
                        JMenuItem textMenuItem = new JMenuItem();
                        insertMenu.add(textMenuItem);
                        textMenuItem.setText("文本动画");
                        textMenuItem.setAccelerator(KeyStroke.getKeyStroke('T', KeyEvent.CTRL_DOWN_MASK));
                        textMenuItem.setActionCommand(CMD_TEXT);
                        textMenuItem.addActionListener(eventHandler);
                    }
                }
                {
                    JMenu settingMenu = new JMenu();
                    mainMenuBar.add(settingMenu);
                    settingMenu.setText("设置");
                    {
                        JMenuItem canvasMenuItem = new JMenuItem();
                        settingMenu.add(canvasMenuItem);
                        canvasMenuItem.setText("画布属性");
                        canvasMenuItem.setAccelerator(KeyStroke.getKeyStroke('R', KeyEvent.CTRL_DOWN_MASK));
                        canvasMenuItem.setActionCommand(CMD_CANVAS_PREFERENCES);
                        canvasMenuItem.addActionListener(eventHandler);
                    }
                    {
                        JMenuItem exportMenuItem = new JMenuItem();
                        settingMenu.add(exportMenuItem);
                        exportMenuItem.setText("导出选项");
                        exportMenuItem.setActionCommand(CMD_GIF_EXPORT_PREFERENCES);
                        exportMenuItem.addActionListener(eventHandler);
                        exportMenuItem.setEnabled(false);
                    }
                }
                {
                    JMenu helpMenu = new JMenu();
                    mainMenuBar.add(helpMenu);
                    helpMenu.setText("帮助");
                    {
                        JMenuItem menuItem = new JMenuItem();
                        helpMenu.add(menuItem);
                        menuItem.setText("使用手册");
                        menuItem.setActionCommand(CMD_HELP);
                        menuItem.addActionListener(eventHandler);
                        menuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
                    }
                    {
                        JMenuItem menuItem = new JMenuItem();
                        helpMenu.add(menuItem);
                        menuItem.setText("个人主页");
                        menuItem.setActionCommand(CMD_HOME_PAGE);
                        menuItem.addActionListener(eventHandler);
                    }
                    {
                        JMenuItem aboutMenuItem = new JMenuItem();
                        helpMenu.add(aboutMenuItem);
                        aboutMenuItem.setText("关于 Was Tools");
                        aboutMenuItem.setActionCommand(CMD_ABOUT);
                        aboutMenuItem.addActionListener(eventHandler);
                    }
                }
            }
        }
        return mainMenuBar;
    }

    /**
     * 返回WDF对应的TreePath
     *
     * @param wdf
     * @return
     */
    private TreePath getPathForWdf(WdfFile wdf) {
        DefaultTreeModel treeModel = (DefaultTreeModel) filelistTree.getModel();
        DefaultMutableTreeNode node;
        int count = treeModel.getChildCount(filelistTreeRoot);
        for (int i = 0; i < count; i++) {
            node = (DefaultMutableTreeNode) treeModel.getChild(filelistTreeRoot, i);
            if (node.getUserObject() == wdf) {
                return new TreePath(treeModel.getPathToRoot(node));
            }
        }
        return null;
    }

    private JPopupMenu getPreviewCanvasPopMenu() {
        if (previewCcanvasPopupMenu == null) {
            previewCcanvasPopupMenu = new JPopupMenu();
            {
                JMenuItem menuItem = new JMenuItem("属性");
                menuItem.setActionCommand(CMD_PREVIEW_CANVAS_PREFERENCES);
                menuItem.addActionListener(eventHandler);
                previewCcanvasPopupMenu.add(menuItem);
            }
        }
        return previewCcanvasPopupMenu;
    }

    private WdfFile getSelectedWDF() {
        WdfFile wdf = null;
        TreePath path = filelistTree.getSelectionPath();
        if (path == null && filelistTree.getRowCount() > 0) {
            path = filelistTree.getPathForRow(0);
        }
        if (path != null) {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getPathComponent(1);
            wdf = (WdfFile) node.getUserObject();
        }
        return wdf;
    }

    /**
     * 获得当前选中的WasFile列表
     *
     * @return
     */
    private List<WasFile> getSelectionWasFiles() {
        Vector<WasFile> filelist = new Vector<WasFile>();
        TreePath[] paths = filelistTree.getSelectionPaths();
        if (paths != null) {
            for (int i = 0; i < paths.length; i++) {
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) paths[i].getLastPathComponent();
                Object userObj = node.getUserObject();
                if (userObj instanceof WasFile) {
                    filelist.add((WasFile) userObj);
                }
            }
        }
        return filelist;
    }

    private Component getStatusPanel() throws FileNotFoundException, IOException {
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setSize(767, 26);
        WasIcon icon = new WasIcon(SpriteFactory.loadAnimation("/com/wildbean/resources/icon/statusBar.was"));
        hitsLabel = new JLabel("欢迎使用 " + APPLICATION_NAME, icon, JLabel.LEFT);
        statusPanel.add(hitsLabel);
        Thread update = new Thread() {
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(100);
                        hitsLabel.repaint();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        };
        update.setDaemon(true);
        update.start();
        return statusPanel;
    }

    private JToolBar getToolBar() {
        if (toolBar == null) {
            toolBar = new JToolBar();
            toolBar.setFloatable(false);
            toolBar.setBorder(BorderFactory.createEtchedBorder());
            {
                btnAutoSelect = new JCheckBox("自动选择图层");
                btnAutoSelect.setActionCommand(CMD_AUTO_SELECT);
                btnAutoSelect.addActionListener(eventHandler);
                toolBar.add(btnAutoSelect);
            }
            {
                btnShowBoundary = new JCheckBox();
                toolBar.add(btnShowBoundary);
                btnShowBoundary.setText("显示定界框");
                btnShowBoundary.setActionCommand(CMD_SHOW_BOUNDARY);
                btnShowBoundary.addActionListener(eventHandler);
            }
            toolBar.addSeparator();
            {
                btnAlignSprite = new JButton(Utils.loadIcon("align_sprite.gif"));
                btnAlignSprite.setToolTipText("精灵中心点对齐");
                btnAlignSprite.setActionCommand(CMD_ALIGN_SPRITE);
                btnAlignSprite.addActionListener(eventHandler);
                toolBar.add(btnAlignSprite);
            }
            toolBar.addSeparator();
            {
                btnAlignTop = new JButton(Utils.loadIcon("align_top.gif"));
                toolBar.add(btnAlignTop);
                btnAlignTop.setToolTipText("顶对齐");
                btnAlignTop.setActionCommand(CMD_ALIGN_TOP);
                btnAlignTop.addActionListener(eventHandler);
            }
            {
                btnAlignVerCenter = new JButton(Utils.loadIcon("align_ver_center.gif"));
                toolBar.add(btnAlignVerCenter);
                btnAlignVerCenter.setToolTipText("垂直中齐");
                btnAlignVerCenter.setActionCommand(CMD_ALIGN_VER_CENTER);
                btnAlignVerCenter.addActionListener(eventHandler);
            }
            {
                btnAlignBottom = new JButton(Utils.loadIcon("align_bottom.gif"));
                toolBar.add(btnAlignBottom);
                btnAlignBottom.setToolTipText("底对齐");
                btnAlignBottom.setActionCommand(CMD_ALIGN_BOTTOM);
                btnAlignBottom.addActionListener(eventHandler);
            }
            toolBar.addSeparator();
            {
                btnAlignLeft = new JButton(Utils.loadIcon("align_left.gif"));
                toolBar.add(btnAlignLeft);
                btnAlignLeft.setToolTipText("左对齐");
                btnAlignLeft.setActionCommand(CMD_ALIGN_LEFT);
                btnAlignLeft.addActionListener(eventHandler);
            }
            {
                btnAlignHorCenter = new JButton(Utils.loadIcon("align_hor_center.gif"));
                toolBar.add(btnAlignHorCenter);
                btnAlignHorCenter.setToolTipText("水平中齐");
                btnAlignHorCenter.setActionCommand(CMD_ALIGN_HOR_CENTER);
                btnAlignHorCenter.addActionListener(eventHandler);
            }
            {
                btnAlignRight = new JButton(Utils.loadIcon("align_right.gif"));
                toolBar.add(btnAlignRight);
                btnAlignRight.setToolTipText("右对齐");
                btnAlignRight.setActionCommand(CMD_ALIGN_RIGHT);
                btnAlignRight.addActionListener(eventHandler);
            }
            toolBar.addSeparator();
            {
                JButton canvasPerferences = new JButton("画布属性");
                toolBar.add(canvasPerferences);
                // canvasPerferences.setToolTipText("画布属性");
                canvasPerferences.setActionCommand(CMD_CANVAS_PREFERENCES);
                canvasPerferences.addActionListener(eventHandler);
            }
        }
        return toolBar;
    }

    private Component getTreePanel() {
        JPanel fileListPanel = new JPanel();
        BorderLayout fileListPanelLayout = new BorderLayout();
        fileListPanelLayout.setHgap(5);
        fileListPanel.setLayout(fileListPanelLayout);
        fileListPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(2, 2, 2, 0),
                BorderFactory.createEtchedBorder(BevelBorder.LOWERED)));
        {
            JScrollPane treeScrollPanel = new JScrollPane();
            treeScrollPanel.setBorder(null);
            listPanel = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
            fileListPanel.add(listPanel, BorderLayout.CENTER);
            listPanel.setDividerSize(4);
            listPanel.setDividerLocation(300);
            {
                JPanel treePanel = new JPanel(new BorderLayout(5, 5));
                listPanel.setTopComponent(treePanel);
                treePanel.setBackground(Color.WHITE);
                treePanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
                treePanel.setPreferredSize(new java.awt.Dimension(150, 10));
                treePanel.add(treeScrollPanel, BorderLayout.CENTER);
                filterTextField = new JTextField();
                treePanel.add(filterTextField, BorderLayout.NORTH);
                filterTextField.setPreferredSize(new java.awt.Dimension(100, 22));
                filterTextField.getDocument().addDocumentListener(eventHandler);

            }
            { // preview panel
                JPanel panel = new JPanel(new BorderLayout(0, 2));
                previewCanvas = new PreviewCanvas(120, 120);
                previewCanvas.setComponentPopupMenu(getPreviewCanvasPopMenu());
                panel.add(previewCanvas, BorderLayout.CENTER);
                wasfileNameField = new JTextField();
                wasfileNameField.setActionCommand(CMD_CHANGED_WAS_NAME);
                wasfileNameField.addActionListener(eventHandler);
                panel.add(wasfileNameField, BorderLayout.SOUTH);
                listPanel.setBottomComponent(panel);
            }

            {
                filelistTreeRoot = new DefaultMutableTreeNode("WDF文件列表");
                filterModel = new WasFilterTreeModel(filelistTreeRoot, filter);
                filelistTree = new JTree(filterModel);
                filelistTree.setRootVisible(false);
                filelistTree.setFont(Utils.DEFAULT_FONT);
                filelistTree.setEditable(true);
                filelistTree.setToggleClickCount(1);
                filelistTree.addKeyListener(eventHandler);
                filelistTree.addTreeSelectionListener(eventHandler);
                filelistTree.addMouseListener(eventHandler);
                treeScrollPanel.setViewportView(filelistTree);
                {
                    filelistPopupMenu = new JPopupMenu();
                    filelistTree.setComponentPopupMenu(filelistPopupMenu);
                    {
                        JMenuItem openMenuItem = new JMenuItem();
                        openMenuItem.setText("提取WAS");
                        openMenuItem.setActionCommand(CMD_DISTILL_WAS);
                        openMenuItem.addActionListener(eventHandler);
                        filelistPopupMenu.add(openMenuItem);
                    }
                    {
                        JMenuItem addToCanvasMenuItem = new JMenuItem();
                        addToCanvasMenuItem.setText("提取WAS到当前");
                        addToCanvasMenuItem.setActionCommand(CMD_DISTILL_WAS_CURRENT);
                        addToCanvasMenuItem.addActionListener(eventHandler);
                        filelistPopupMenu.add(addToCanvasMenuItem);
                    }
                    {
                        JSeparator separator = new JSeparator();
                        filelistPopupMenu.add(separator);
                    }
                    {
                        JMenuItem exportMenuItem = new JMenuItem();
                        filelistPopupMenu.add(exportMenuItem);
                        exportMenuItem.setText("导出WAS到...");
                        exportMenuItem.setActionCommand(CMD_EXPORT_WAS);
                        exportMenuItem.addActionListener(eventHandler);
                    }
                    {
                        filelistPopupMenu.addSeparator();
                    }
                    {
                        JMenu sortMenu = new JMenu();
                        filelistPopupMenu.add(sortMenu);
                        sortMenu.setText("排序");
                        {
                            JMenuItem idItem = new JMenuItem();
                            sortMenu.add(idItem);
                            idItem.setText("ID");
                            idItem.setActionCommand(CMD_SORT_BY_ID);
                            idItem.addActionListener(eventHandler);
                        }
                        {
                            JMenuItem idItem = new JMenuItem();
                            sortMenu.add(idItem);
                            idItem.setText("名字");
                            idItem.setActionCommand(CMD_SORT_BY_NAME);
                            idItem.addActionListener(eventHandler);
                        }
                        {
                            JMenuItem idItem = new JMenuItem();
                            sortMenu.add(idItem);
                            idItem.setText("大小");
                            idItem.setActionCommand(CMD_SORT_BY_SIZE);
                            idItem.addActionListener(eventHandler);
                        }
                    }
                    filelistPopupMenu.addSeparator();
                    {
                        JMenuItem expandMenu = new JMenuItem();
                        filelistPopupMenu.add(expandMenu);
                        expandMenu.setText("展开WDF");
                        expandMenu.setActionCommand(CMD_EXPAND_WDF);
                        expandMenu.addActionListener(eventHandler);
                    }
                    {
                        JMenuItem collapseMenu = new JMenuItem();
                        filelistPopupMenu.add(collapseMenu);
                        collapseMenu.setText("折叠WDF");
                        collapseMenu.setActionCommand(CMD_COLLAPSE_WDF);
                        collapseMenu.addActionListener(eventHandler);
                    }
                    filelistPopupMenu.addSeparator();
                    {
                        JMenuItem closeMenu = new JMenuItem();
                        filelistPopupMenu.add(closeMenu);
                        closeMenu.setText("关闭WDF文件");
                        closeMenu.setActionCommand(CMD_CLOSE_WDF);
                        closeMenu.addActionListener(eventHandler);
                    }

                }
            }
        }
        return fileListPanel;
    }

    private void initGUI() {
        try {
            this.setTitle(APPLICATION_NAME);
            setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            JSplitPane mainPanel = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
            mainPanel.setLeftComponent(getTreePanel());
            mainPanel.setRightComponent(getLayerPanel());
            mainPanel.setDividerLocation(150);
            mainPanel.setOneTouchExpandable(true);
            add(mainPanel, BorderLayout.CENTER);
            mainPanel.setBorder(BorderFactory.createEtchedBorder(BevelBorder.LOWERED));
            mainPanel.setDividerSize(6);
            setJMenuBar(getMainMenuBar());
            add(getStatusPanel(), BorderLayout.SOUTH);
            getContentPane().add(getToolBar(), BorderLayout.NORTH);
            pack();
            this.setSize(775, 580);
            setLocationRelativeTo(null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 打开普通格式的图像jpg,png,gif
     *
     * @param file
     * @param newWindow
     */
    private void openImage(File file, boolean newWindow) {
        Image image = Utils.loadImage(file);
        String name = file.getName();
        CanvasImage canvasImage = new StandardCanvasImage(image, name);
        if (newWindow || curCanvas == null) {
            newCanvasFrame(new Canvas(canvasImage), name);
        } else {
            curCanvas.addImage(canvasImage);

        }
        curCanvas.setDirty(false);
        updateLayerPanel();

    }

    /**
     * 新建一个画布窗口
     *
     * @param canvas
     * @param name
     */
    private void newCanvasFrame(Canvas canvas, String name) {
        JInternalFrame jif = new CanvasInternalFrame(canvas, name);
        jif.addInternalFrameListener(eventHandler);
        desktop.add(jif);
        int x = (desktop.getWidth() - jif.getWidth()) / 2;
        int y = (desktop.getHeight() - jif.getHeight()) / 2;
        if (x < 0)
            x = 0;
        if (y < 0)
            y = 0;
        jif.setLocation(x, y);
    }

    private void newCanvasFrame(Canvas canvas) {
        newCanvasFrame(canvas, canvas.getCanvasName());
    }

    private void newFrame(String title, Container content) {
        JInternalFrame jif = new JInternalFrame(title, true, true, true, true);
        jif.setSize(400, 300);
        jif.setContentPane(content);
        jif.setVisible(true);
        desktop.add(jif);
        int x = (desktop.getWidth() - jif.getWidth()) / 2;
        int y = (desktop.getHeight() - jif.getHeight()) / 2;
        if (x < 0)
            x = 0;
        if (y < 0)
            y = 0;
        jif.setLocation(x, y);
    }

    /**
     * 打开WAS文件
     *
     * @param is
     * @param newWindow
     * @throws IOException
     */
    private void openWasFile(InputStream is, String name, boolean newWindow) throws IOException {
        if (is != null) {
            CanvasImage canvasImage = new SpriteCanvasImage(WasDecoder.loadImage(is), name);
            if (newWindow || curCanvas == null) {
                newCanvasFrame(new Canvas(canvasImage));
            } else {
                curCanvas.addImage(canvasImage);
            }
            curCanvas.setDirty(false);
            updateLayerPanel();
        }
    }

    private void openWdfFile(File file) {
        WdfFile wdf = new WdfFile(file.getAbsolutePath());
        createWdfTree(-1, wdf, false);
        filelistTree.updateUI();
    }

    /**
     * 预览WAS动画
     *
     * @param bis
     * @param fnode
     * @throws IOException
     */
    private void previewWAS(SeekByteArrayInputStream bis, WasFile fnode) throws IOException {
        clearPreviewCanvas();
        CanvasImage image = new SpriteCanvasImage(WasDecoder.loadImage(bis), fnode.toString());
        previewCanvas.setImage(image);
        previewNode = fnode;
        wasfileNameField.setText(fnode.toString());
    }

    /**
     * 删除指定WDF对应的树结点
     *
     * @param wdf
     */
    private int removeWdfTree(WdfFile wdf) {
        int count = filterModel.getChildCount(filelistTreeRoot);
        DefaultMutableTreeNode node;
        for (int i = 0; i < count; i++) {
            node = (DefaultMutableTreeNode) filterModel.getChild(filelistTreeRoot, i);
            if (node.getUserObject() == wdf) {
                filterModel.removeNodeFromParent(node);
                return i;
            }
        }
        return -1;
    }

    private void setHits(String hits) {
        setHits(hits, HitsType.INFORMATION);
    }

    /**
     * 设置状态栏信息
     *
     * @param hits
     */
    private void setHits(String hits, HitsType type) {
        switch (type) {
            case ERROR:
                hitsLabel.setForeground(Color.RED);
                break;
            case WARNING:
                hitsLabel.setForeground(Color.BLUE);
                break;
            case QUESTION:
                hitsLabel.setForeground(Color.BLACK);
                break;
            default:
                hitsLabel.setForeground(Color.BLACK);
        }
        hitsLabel.setText(hits);
    }

    private void updateLayerPanel() {
        // remove old current canvas
        if (curCanvas != null) {
            curCanvas.removePropertyChangeListener(eventHandler);
            curCanvas.remove(getCanvasPopMenu());
        }
        curCanvas = null;
        // get current canvas
        JInternalFrame frame = desktop.getSelectedFrame();
        CanvasInternalFrame cFrame = null;
        if (frame instanceof CanvasInternalFrame) {
            cFrame = (CanvasInternalFrame) frame;
            curCanvas = cFrame.getCanvas();
            curCanvas.addPropertyChangeListener(eventHandler);
            curCanvas.setComponentPopupMenu(getCanvasPopMenu());
        }
        layerListModel.removeAllElements();
        if (curCanvas != null) {
            frame.setTitle(curCanvas.isDirty() ? "*" + curCanvas.getCanvasName() : curCanvas.getCanvasName());
            setTitle(APPLICATION_NAME + " - " + frame.getTitle());

            // rebuild layer list panel
            Vector<CanvasImage> images = curCanvas.getImages();
            for (CanvasImage image : images) {
                layerListModel.addElement(image);
            }

            // 打开文件后自动选中第一个
            if (curCanvas.curImage == null && curCanvas.getImages().size() > 0) {
                curCanvas.setCurrentImage(curCanvas.getImages().get(0));
            }
            layerList.setSelectedValue(curCanvas.curImage, true);
            // !!!can't call setLastSeletedItem(curCanvas.curImage)
            curCanvas.setAutoSelect(btnAutoSelect.isSelected());
            curCanvas.setShowBoundary(btnShowBoundary.isSelected());
        } else {
            // layerListModel.removeAllElements();
            layerInfoText.setText(null);
            setTitle(APPLICATION_NAME);
        }
    }

    public static Image createImage(WasImage wasImage) {
        int width = wasImage.width;
        int height = wasImage.height;
        BufferedImage tmpImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = tmpImage.createGraphics();
        g2d.fillRect(0, 0, width, height);
        WasFrame frame = wasImage.frames[0][0];
        frame.drawCenter(tmpImage.getRaster(), wasImage.xCenter, wasImage.yCenter);
        return tmpImage;
    }
}
