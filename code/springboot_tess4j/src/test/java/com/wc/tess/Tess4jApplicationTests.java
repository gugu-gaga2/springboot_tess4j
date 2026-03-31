package com.wc.tess;

import com.wc.tess.config.Tess4jConfiguration;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

@SpringBootTest
public class Tess4jApplicationTests {

    @Autowired
    private Tess4jConfiguration tess4jConfiguration;

    @Test
    public void testChinese() throws TesseractException {
        long start = System.currentTimeMillis();

        ITesseract iTesseract = new Tesseract();

        //设置字体库路径
        iTesseract.setDatapath(tess4jConfiguration.getDataPath());

        //设置语言
        iTesseract.setLanguage(tess4jConfiguration.getChineseTrainData());

        File file = new File("D:\\Learning\\projects\\SpringBoot_Tess4j\\tessdata\\CaiXuKun-Chinese.png");

        //识别图片
        String result = iTesseract.doOCR(file);

        long end = System.currentTimeMillis();

        System.out.println("耗时：" + (end - start) + "ms");
        System.out.println(result);
    }

    @Test
    public void testEnglish() throws Exception {
        long start = System.currentTimeMillis();

        ITesseract iTesseract = new Tesseract();

        //设置字体库路径
        iTesseract.setDatapath(tess4jConfiguration.getDataPath());

        //设置语言
        iTesseract.setLanguage(tess4jConfiguration.getEnglishTrainData());

        // 设置OCR引擎模式为LSTM
        iTesseract.setOcrEngineMode(1);
        // 设置页面分割模式 - 自动
        iTesseract.setPageSegMode(3);

        File file = new File("D:\\Learning\\projects\\SpringBoot_Tess4j\\tessdata\\CaiXuKun-English.png");

        // 图片放大预处理
        BufferedImage image = ImageIO.read(file);
        int newWidth = image.getWidth() * 4;
        int newHeight = image.getHeight() * 4;
        BufferedImage scaledImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = scaledImage.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(image, 0, 0, newWidth, newHeight, null);
        graphics.dispose();

        //识别图片
        String result = iTesseract.doOCR(scaledImage);

        long end = System.currentTimeMillis();

        System.out.println("耗时：" + (end - start) + "ms");
        System.out.println(result);

    }

    @Test
    public void testChiAndEng() throws Exception {
        long start = System.currentTimeMillis();

        ITesseract iTesseract = new Tesseract();

        //设置字体库路径
        iTesseract.setDatapath(tess4jConfiguration.getDataPath());

        //设置语言
        iTesseract.setLanguage(tess4jConfiguration.getChineseTrainData());

        // 设置OCR引擎模式为LSTM
        iTesseract.setOcrEngineMode(1);
        // 设置页面分割模式 - 自动
        iTesseract.setPageSegMode(3);

        File file = new File("D:\\Learning\\projects\\SpringBoot_Tess4j\\tessdata\\ParagraphWithChineseAndEnglish.png");

        // 图片放大预处理
        BufferedImage image = ImageIO.read(file);
        int newWidth = image.getWidth() * 4;
        int newHeight = image.getHeight() * 4;
        BufferedImage scaledImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = scaledImage.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(image, 0, 0, newWidth, newHeight, null);
        graphics.dispose();

        //识别图片
        String result = iTesseract.doOCR(scaledImage);

        long end = System.currentTimeMillis();

        System.out.println("耗时：" + (end - start) + "ms");
        System.out.println(result);
    }
}
