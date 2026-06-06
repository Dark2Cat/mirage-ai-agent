package com.mirage.aiagent.tools;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * @description: 网页抓取工具
 * @author: JOtiancheng
 * @date: 2026-06-06 18:23
 */
@Slf4j
public class WebScrapeTool {

    @Tool(description = "抓取网页内容")
    public String webScrape(@ToolParam (description = "要抓取的网页URL") String url) {
        log.info("开始抓取网页内容。。。");
        // 使用网页抓取工具进行网页抓取
        try {
            Document doc = Jsoup.connect(url).get();
            return doc.html();
        } catch (Exception e) {
            return "网页抓取失败：" + e.getMessage();
        }
    }
}
