# 用 SpringBoot + Tess4j 优雅实现图像文字识别

## 什么是 Tess4j

### OCR

OCR 是 "Optical Character Recognition"（光学字符识别）的缩写，它是一种技术，能够将不同形式的文档（如纸质文档、PDF 文件或图像）中的打印文本、手写文本或其他类型的数据转换为机器可编辑和可搜索的数据格式，如文本文件或电子文档。

OCR 技术的工作流程通常包括以下几个步骤：

- **图像预处理：** 这一步包括图像的获取、二值化、去噪、旋转校正、分割等，以提高后续识别的准确性。
- **文本检测：** 在图像中定位文本的位置，通常是通过检测文本的行、单词或字符边界。
- **特征提取：** 从图像中提取文本的特征，这些特征将用于识别过程。
- **字符识别：** 这一步涉及将提取的特征与已知字符的模式进行匹配，以识别每个字符。
- **后处理：** 这一步包括对识别结果进行校对、格式化、布局分析等，以提高整体的可读性和准确性。

OCR 技术的应用非常广泛，包括：

- **文档管理：** 将纸质文档转换为电子文档，便于存储和搜索。
- **数据输入：** 自动从表格、表单等文档中提取数据，减少手动输入的工作量。
- **内容分析：** 从大量文档中提取信息，用于数据分析或知识管理。
- **辅助技术：** 帮助视力障碍人士通过语音合成将文本转换为语音。

### Tesseract OCR

Tesseract OCR（光学字符识别）是一个开源的 OCR 引擎，最初由 HP 实验室开发，并在 2005 年开源，之后由 Google 赞助并继续开发。它是目前最准确、最流行的开源 OCR 工具之一。

### Tess4j

Tess4J 是一个 Java 库，它是 Tesseract OCR 引擎的 Java 封装器。Tess4J 允许 Java 开发者轻松地将 Tesseract OCR 的功能集成到他们的 Java 应用程序中。通过 Tess4J，Java 程序可以调用 Tesseract 来执行光学字符识别（OCR）任务，即将图像中的文字转换为可编辑和可搜索的文本格式。

Tess4j 的特点：

- **易于集成：** Tess4J 提供了简单的 API，使得在 Java 应用程序中使用 Tesseract 变得非常容易。
- **跨平台：** Tess4J 可以在任何支持 Java 的操作系统上运行，包括 Windows、macOS 和 Linux。
- **功能丰富：** Tess4J 支持 Tesseract 的所有主要功能，包括多语言识别、自定义训练等。
- **社区支持：** 作为一个开源项目，Tess4J 拥有一个活跃的社区，提供支持和更新。



## 下载字体库

下载地址：https://github.com/tesseract-ocr/tessdata

**中文字体库** chi_sim.traineddata

**英文字体库** eng.traineddata

存放位置：

D:\Learning\projects\SpringBoot_Tess4j\tessdata

![](img/data.png)

## 在springboot项目中集成Tess4j

springboot 3.x.x + JDK 17

### 1.创建Maven项目并引入依赖

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.1</version>
        <relativePath/>
    </parent>

    <groupId>com.wc.tess</groupId>
    <artifactId>springboot_tess4j</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <java.version>17</java.version>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>net.sourceforge.tess4j</groupId>
            <artifactId>tess4j</artifactId>
            <version>4.1.0</version>
        </dependency>

    </dependencies>

</project>
```

### 2.写配置文件

```yml
server:
  port: 11014

tess4j:
  data-path: D:\Learning\projects\SpringBoot_Tess4j\tessdata
  chinese-train-data: chi_sim
  english-train-data: eng
```

### 3.写配置类

```java
package com.wc.tess.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(Tess4jConfiguration.class)
@ConfigurationProperties(prefix = "tess4j")
public class Tess4jConfiguration {
    private String dataPath;
    private String chineseTrainData;
    private String englishTrainData;

    public String getDataPath() {
        return dataPath;
    }
    public void setDataPath(String dataPath) {
        this.dataPath = dataPath;
    }

    public String getEnglishTrainData() {
        return englishTrainData;
    }
    public void setEnglishTrainData(String englishTrainData) {
        this.englishTrainData = englishTrainData;
    }

    public String getChineseTrainData() {
        return chineseTrainData;
    }

    public void setChineseTrainData(String chineseTrainData) {
        this.chineseTrainData = chineseTrainData;
    }
}

```

### 4.测试

#### 测试中文

```java
package com.wc.tess;

import com.wc.tess.config.Tess4jConfiguration;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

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
}

```

测试图片

![](img/CaiXuKun-Chinese.png)

测试结果

![](img/chi_result.png)



#### 测试英文

```cpp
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
```

> 这里我用测试中文的代码，也能运行，但是效果不明显，要么没打印，要么说图片太小，所以这里做了处理：
>
> 1.设置OCR引擎模式为LSTM
>
> 2.设置页面分割模式 - 自动
>
> 3.图片放大预处理

测试图片

![](img/CaiXuKun-English.png)

测试结果

![](img/eng_result.png)

#### 测试中英文

```cpp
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
```

![](img/ParagraphWithChineseAndEnglish.png)

![](img/chi_eng_result.png)



ok!!!





