package com.mirage.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import static com.mirage.aiagent.constant.FileConstant.FILE_SAVE_DIR;

/**
 * @description: 文件操作工具
 * @author: JOtiancheng
 * @date: 2026-06-06 17:25
 */
public class FileOperationTool {

    private final String FILE_DIR = FILE_SAVE_DIR + "/file";

    @Tool(description = "读取文件内容")
    public String readFile(@ToolParam(description = "要读取的文件名称") String fileName) {
        String filePath = FILE_DIR + "/" + fileName;
        try {
            return FileUtil.readUtf8String(filePath);
        } catch (Exception e) {
            return "读取文件内容失败: " + e.getMessage();
        }
    }

    @Tool(description = "写入文件内容")
    public String writeFile(
            @ToolParam(description = "要写入的文件名称") String fileName,
            @ToolParam(description = "要写入的内容") String content) {

        String filePath = FILE_DIR + "/" + fileName;
        try {
            // 创建目录
            FileUtil.mkdir(FILE_DIR);
            FileUtil.writeUtf8String(content, filePath);
            return "写入文件成功: " + filePath;
        } catch (Exception e) {
            return "写入文件失败: " + e.getMessage();
        }
    }


}
