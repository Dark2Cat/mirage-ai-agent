package com.mirage.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import static com.mirage.aiagent.constant.FileConstant.FILE_SAVE_DIR;

/**
 * @description: PDF生成工具
 * @author: JOtiancheng
 * @date: 2026-06-06 17:34
 */
public class PDFGenerateTool {

    @Tool(description = "生成PDF文件")
    public String generatePDF(
            @ToolParam(description = "生成的PDF文件名称") String fileName,
            @ToolParam(description = "PDF文件的内容") String content) {

        String fileDir = FILE_SAVE_DIR + "/pdf";
        String filePath = fileDir + "/" + fileName;

        try {
            // 创建目录
            FileUtil.mkdir(fileDir);
            try (
                    PdfWriter writer = new PdfWriter(filePath);
                    PdfDocument document = new PdfDocument(writer);
                    Document doc = new Document(document);
            ) {
                // 使用内置中文字体
                PdfFont font = PdfFontFactory.createFont("STSongStd-Light", "UniGB-UCS2-H");
                doc.setFont(font);
                // 创建段落
                Paragraph paragraph = new Paragraph(content);
                doc.add(paragraph);

                return "生成PDF文件成功：" + filePath;
            }
        } catch (Exception e) {
            return "生成PDF文件失败：" + e.getMessage();
        }
    }
}
