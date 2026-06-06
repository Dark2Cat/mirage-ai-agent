package com.mirage.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.mirage.aiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * @description: 资源下载工具
 * @author: JOtiancheng
 * @date: 2026-06-06 17:47
 */
public class ResourceDownLoadTool {

    @Tool(description = "根据URL下载网络资源")
    public String downloadResource(
            @ToolParam(description = "下载的URL") String url,
            @ToolParam(description = "保存的文件名") String fileName) {

        String fileDir = FileConstant.FILE_SAVE_DIR + "/download";
        String filePath = fileDir + "/" + fileName;
        try {
            // 创建目录
            FileUtil.mkdir(fileDir);
            // 下载文件
            HttpUtil.downloadFile(url, filePath);
            return "资源下载成功: " + filePath;
        } catch (Exception e) {
            return "资源下载失败: " + e.getMessage();
        }
    }
}
