package com.jmhxy.encoder;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.IOException;
import java.io.InputStream;
import java.util.Vector;

import com.jmhxy.animation.WasFrame;
import com.jmhxy.animation.WasImage;
import com.jmhxy.util.SeekByteArrayInputStream;
import org.jdom2.output.support.SAXTarget;

//FIXME 帧大小为0*0的情况!!

/**
 * 又要省又要快又要统一，3大矛盾
 *
 * @author Langlauf
 * @date
 */
public class WasDecoder {

    static final int TYPE_ALPHA = 0x00;// 前2位

    static final int TYPE_ALPHA_PIXEL = 0x20;// 前3位 0010 0000

    static final int TYPE_ALPHA_REPEAT = 0x00;// 前3位

    static final int TYPE_FLAG = 0xC0;// 2进制前2位 1100 0000

    static final int TYPE_PIXELS = 0x40;// 以下前2位 0100 0000

    static final int TYPE_REPEAT = 0x80;// 1000 0000

    static final int TYPE_SKIP = 0xC0; // 1100 0000

    static final String WAS_FILE_TAG = "SP";

    static final String TCP_FILE_TAG = "SH";

    static final int WAS_IMAGE_HEADER_SIZE = 12;

    // 中心点(x,y)
    int centerX;

    int centerY;

    /** 帧延时 */
    Vector<Integer> delays;

    int frameCount;

    int height;

    static short imageHeaderSize;

    Vector<Image> images;

    static short[] palette;

    int spriteCount;

    // size
    int width;

    public WasDecoder() {
        palette = new short[256];
        images = new Vector<Image>();
        delays = new Vector<Integer>();

    }

    /**
     * 将图像数据画到Image上
     */
    public void draw(int[][] pixels, WritableRaster raster, int x, int y, int w, int h) {
        int iArray[] = new int[4];
        for (int y1 = 0; y1 < h && y1 + y < height; y1++) {
            for (int x1 = 0; x1 < w && x1 + x < width; x1++) {
                iArray[0] = ((pixels[y1][x1] >>> 11) & 0x1F) * 0xFF / 0x1F;
                iArray[1] = ((pixels[y1][x1] >>> 5) & 0x3f) * 0xFF / 0x3F;
                iArray[2] = (pixels[y1][x1] & 0x1F) * 0xFF / 0x1F;
                iArray[3] = ((pixels[y1][x1] >>> 16) & 0x1f) * 0xFF / 0x1F;
                raster.setPixel(x1 + x, y1 + y, iArray);
            }
        }
    }

    public short[] getPalette() {
        return palette;
    }

    public int getCenterX() {
        return centerX;
    }

    public int getCenterY() {
        return centerY;
    }

    public Image getFrame(int index) {
        return images.get(index);
    }

    public Vector<Image> getFrames() {
        return (Vector<Image>) images.clone();
    }

    public int getDelay(int index) {
        int i = 1;
        if (index < delays.size()) {
            i = delays.get(index);
        }
        return i;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public int getSpriteCount() {
        return spriteCount;
    }

    public int getFrameCount() {
        return frameCount;
    }

    public void load(InputStream in) throws Exception {
        byte[] buf;

        images.clear();
        delays.clear();
        buf = new byte[in.available()];
        int a = 0, count = 0;
        while (in.available() > 0) {
            a = in.read(buf, count, in.available());
            count += a;
        }

        // construct a new seekable stream
        SeekByteArrayInputStream sIn = new SeekByteArrayInputStream(buf);
        buf = new byte[2];
        sIn.read(buf, 0, 2);
        String flag = new String(buf, 0, 2);
        if (!WAS_FILE_TAG.equals(flag) && !TCP_FILE_TAG.equals(flag)) {
            throw new Exception("文件头标志错误:" + flag);
        }

        // was 信息
        imageHeaderSize = sIn.readUnsignedShort();
        spriteCount = sIn.readUnsignedShort();
        frameCount = sIn.readUnsignedShort();
        width = sIn.readUnsignedShort();
        height = sIn.readUnsignedShort();
        centerX = sIn.readUnsignedShort();
        centerY = sIn.readUnsignedShort();

        // 读取帧延时信息
        int len = imageHeaderSize - WAS_IMAGE_HEADER_SIZE;
        if (len < 0) {
            throw new Exception("帧延时信息错误: " + len);
        }
        for (int i = 0; i < len; i++) {
            delays.add(sIn.read());
        }

        // 读取调色板
        sIn.seek(imageHeaderSize + 4);
        for (int i = 0; i < 256; i++) {
            palette[i] = sIn.readUnsignedShort();
        }
        // 帧偏移列表
        int[] frameOffsets = new int[spriteCount * frameCount];
        sIn.seek(imageHeaderSize + 4 + 512);
        for (int i = 0; i < spriteCount; i++) {
            for (int n = 0; n < frameCount; n++) {
                frameOffsets[i * frameCount + n] = sIn.readInt();
            }
        }
        // 帧信息
        int frameX, frameY, frameWidth, frameHeight;
        for (int i = 0; i < spriteCount; i++) {
            for (int n = 0; n < frameCount; n++) {
                int offset = frameOffsets[i * frameCount + n];
                BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                if (offset != 0) {//non-blank frame
                    sIn.seek(offset + imageHeaderSize + 4);
                    frameX = sIn.readInt();
                    frameY = sIn.readInt();
                    frameWidth = sIn.readInt();
                    frameHeight = sIn.readInt();
                    // 行像素数据偏移
                    int[] lineOffsets = new int[frameHeight];
                    for (int l = 0; l < frameHeight; l++) {
                        lineOffsets[l] = sIn.readInt();
                    }
                    // 解析帧数据
                    int[][] pixels = parse(sIn, offset, lineOffsets, frameWidth, frameHeight);
                    draw(pixels, image.getRaster(), centerX - frameX, centerY - frameY, frameWidth, frameHeight);
                }
                images.add(image);
            }
        }
    }

    public void load(String filename) throws Exception {
        InputStream fileIn = getClass().getResourceAsStream(filename);
        load(fileIn);
    }

    private static int[][] parse(SeekByteArrayInputStream in, int frameOffset, int[] lineOffsets, int frameWidth,
                                 int frameHeight) throws IOException {
        int[][] pixels = new int[frameHeight][frameWidth];
        int b;
        int x;
        int c;
        int index;
        int count;
        for (int y = 0; y < frameHeight; y++) {
            x = 0;
            in.seek(lineOffsets[y] + frameOffset + imageHeaderSize + 4);
            while (x < frameWidth) {
                b = in.read();
                switch ((b & TYPE_FLAG)) {
                    case TYPE_ALPHA:
                        if ((b & TYPE_ALPHA_PIXEL) > 0) {
                            index = in.read();
                            c = palette[index];
                            // palette[index]=0;

                            pixels[y][x++] = c + ((b & 0x1F) << 16);
                        } else if (b != 0) {// ???
                            count = b & 0x1F;// count
                            b = in.read();// alpha
                            index = in.read();
                            c = palette[index];
                            // palette[index]=0;

                            for (int i = 0; i < count; i++) {
                                pixels[y][x++] = c + ((b & 0x1F) << 16);
                            }
                        } else {// block end
                            if (x > frameWidth) {
                                System.err.println("block end error: [" + y + "][" + x + "/" + frameWidth + "]");
                                continue;
                            } else if (x == 0) {
                                // System.err.println("x==0");
                            } else {
                                x = frameWidth;// set the x value to break the 'while' sentences
                            }
                        }
                        break;
                    case TYPE_PIXELS:
                        count = b & 0x3F;
                        for (int i = 0; i < count; i++) {
                            index = in.read();
                            pixels[y][x++] = palette[index] + (0x1F << 16);
                            // palette[index]=0;

                        }
                        break;
                    case TYPE_REPEAT:
                        count = b & 0x3F;
                        index = in.read();
                        c = palette[index];
                        // palette[index]=0;

                        for (int i = 0; i < count; i++) {
                            pixels[y][x++] = c + (0x1F << 16);
                        }
                        break;
                    case TYPE_SKIP:
                        count = b & 0x3F;
                        x += count;
                        break;
                }
            }
            if (x > frameWidth)
                System.err.println("block end error: [" + y + "][" + x + "/" + frameWidth + "]");
        }
        return pixels;
    }

    /**
     * 从流加载一个Was图像
     *
     * @param is
     * @return
     * @throws IOException
     */
    public static WasImage loadImage(InputStream is) throws IOException {

        int[] frameDelays = null;
        SeekByteArrayInputStream in;
        if (is instanceof SeekByteArrayInputStream) {
            in = (SeekByteArrayInputStream) is;
        } else {
            byte[] buf = new byte[is.available()];
            is.read(buf);
            in = new SeekByteArrayInputStream(buf);
        }
        // check
        byte[] buf = new byte[2];
        in.read(buf, 0, 2);
        String tag = new String(buf, 0, 2);
        if (!WAS_FILE_TAG.equals(tag) && !TCP_FILE_TAG.equals(tag)) {
            in.close();
            throw new IllegalArgumentException("非WAS文件格式!");
        }
        imageHeaderSize = in.readUnsignedShort();
        int len = imageHeaderSize - WAS_IMAGE_HEADER_SIZE;
        if (len < 0) {
            in.close();
            throw new IllegalArgumentException("帧延时信息错误！");
        }
        int spriteCount = in.readUnsignedShort();
        int frameCount = in.readUnsignedShort();
        int width = in.readUnsignedShort();
        int height = in.readUnsignedShort();
        int xCenter = in.readUnsignedShort();
        int yCenter = in.readUnsignedShort();
        if (len > 0) {
            frameDelays = new int[len];
            for (int i = 0; i < frameDelays.length; i++) {
                frameDelays[i] = in.read();
            }
        }
        in.seek(imageHeaderSize + 4);
        for (int i = 0; i < 256; i++) {
            palette[i] = in.readUnsignedShort();
        }
        WasFrame[][] frames = new WasFrame[spriteCount][frameCount];
        int[][] frameOffset = new int[spriteCount][frameCount];
        in.seek(imageHeaderSize + 4 + 512);
        for (int i = 0; i < spriteCount; i++) {
            for (int n = 0; n < frameCount; n++) {// 帧偏移列表
                frameOffset[i][n] = in.readInt();
                WasFrame frame = new WasFrame();
                if (frameDelays != null && n < frameDelays.length) {
                    frame.delay = frameDelays[n];
                }
                frames[i][n] = frame;
            }
        }
        for (int i = 0; i < spriteCount; i++) {// 帧信息
            for (int n = 0; n < frameCount; n++) {
                WasFrame frame = frames[i][n];
                int offset = frameOffset[i][n];
                if (offset == 0)
                    continue;// blank frame
                in.seek(offset + imageHeaderSize + 4);
                frame.xCenter = in.readInt();
                frame.yCenter = in.readInt();
                frame.width = in.readInt();
                frame.height = in.readInt();
                int[] lineOffsets = new int[frame.height];
                for (int l = 0; l < frame.height; l++) {// 行像素数据偏移
                    lineOffsets[l] = in.readInt();
                }
                frame.pixels = parse(in, offset, lineOffsets, frame.width, frame.height);// 解析帧数据
            }
        }
        in.close();
        WasImage wasImage = new WasImage();
        wasImage.frameCount = frameCount;
        wasImage.spriteCount = spriteCount;
        wasImage.frames = frames;
        wasImage.width = width;
        wasImage.height = height;
        wasImage.xCenter = xCenter;
        wasImage.yCenter = yCenter;
        wasImage.palette = palette;
        return wasImage;
    }
}
