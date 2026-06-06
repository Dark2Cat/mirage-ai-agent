package com.mirage.aiagent.tools;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.HashMap;
import java.util.Map;

/**
 * @description: 网页搜索工具 - 基于SearchApi和百度搜索引擎
 * @author: JOtiancheng
 * @date: 2026-05-27 17:37
 */
public class WebSearchTool {

    /**
     * SearchApi 搜索服务地址
     */
    private static final String SEARCH_API_URL = "https://serpapi.com/search";

    /**
     * 默认搜索结果数量
     */
    private static final int DEFAULT_NUM_RESULTS = 10;

    /**
     * 最大搜索结果数量
     */
    private static final int MAX_NUM_RESULTS = 20;

    /**
     * 搜索超时时间（毫秒）
     */
    private static final int SEARCH_TIMEOUT = 10000;

    /**
     * 搜索API密钥，可通过环境变量或配置文件注入
     */
    private String apiKey;

    public WebSearchTool(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * 使用百度搜索引擎进行网页搜索
     *
     * @param query 搜索关键词
     * @return 搜索结果JSON字符串，包含标题、链接、摘要等信息
     */
    @Tool(description = "Use Baidu search engine to search the web for current information. " +
            "Returns search results including title, link, and snippet. " +
            "Use this tool when you need to find up-to-date information or verify facts.")
    public String search(@ToolParam(description = "The search query string") String query) {
        return searchWithNum(query, DEFAULT_NUM_RESULTS);
    }

    /**
     * 使用百度搜索引擎进行网页搜索（可指定结果数量）
     *
     * @param query      搜索关键词
     * @param numResults 返回结果数量（1-20）
     * @return 搜索结果JSON字符串，包含标题、链接、摘要等信息
     */
    @Tool(description = "Use Baidu search engine to search the web with customizable result count. " +
            "Returns search results including title, link, and snippet.")
    public String searchWithNum(
            @ToolParam(description = "The search query string") String query,
            @ToolParam(description = "Number of search results to return (1-20, default 10)") Integer numResults) {
        
        // 参数验证
        if (query == null || query.trim().isEmpty()) {
            return createErrorResponse("搜索关键词不能为空");
        }

        // 限制结果数量
        int results = numResults != null ? Math.min(numResults, MAX_NUM_RESULTS) : DEFAULT_NUM_RESULTS;
        if (results < 1) {
            results = DEFAULT_NUM_RESULTS;
        }

        // API密钥检查
        String apikey = this.apiKey;
        if (apikey == null || apikey.trim().isEmpty()) {
            // log.warn("SearchApi API密钥未配置，请在application.yaml中配置searchapi.api-key属性");
            return createErrorResponse("SearchApi API密钥未配置，请在application.yaml中配置searchapi.api-key属性");
        }

        try {
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("api_key", apikey);
            params.put("engine", "baidu");
            params.put("q", query.trim());
            params.put("num", results);

            // log.info("执行百度搜索: query={}, num={}", query.trim(), results);

            // 发送HTTP请求
            String response = HttpUtil.createGet(SEARCH_API_URL)
                    .form(params)
                    .timeout(SEARCH_TIMEOUT)
                    .execute()
                    .body();

            if (response == null || response.isEmpty()) {
                return createErrorResponse("搜索服务返回空响应");
            }

            // 解析响应
            JSONObject jsonResponse = JSONUtil.parseObj(response);
            
            // 检查搜索错误
            if (jsonResponse.containsKey("error")) {
                String errorMsg = jsonResponse.getStr("error");
                // log.error("SearchApi返回错误: {}", errorMsg);
                return createErrorResponse("搜索失败: " + errorMsg);
            }

            // 提取搜索结果
            JSONArray organicResults = jsonResponse.getJSONArray("organic_results");
            if (organicResults == null || organicResults.isEmpty()) {
                return createEmptyResponse(query.trim());
            }

            // 构建格式化的搜索结果
            return formatSearchResults(query.trim(), organicResults);

        } catch (Exception e) {
            // log.error("搜索执行失败: query={}", query, e);
            return createErrorResponse("搜索执行失败: " + e.getMessage());
        }
    }

    /**
     * 格式化搜索结果
     */
    private String formatSearchResults(String query, JSONArray results) {
        StringBuilder sb = new StringBuilder();
        sb.append("搜索关键词: ").append(query).append("\n");
        sb.append("找到 ").append(results.size()).append(" 条结果\n\n");

        for (int i = 0; i < results.size(); i++) {
            JSONObject result = results.getJSONObject(i);
            String title = result.getStr("title", "无标题");
            String link = result.getStr("link", result.getStr("url", "无链接"));
            String snippet = result.getStr("snippet", result.getStr("summary", "无摘要"));

            sb.append("[").append(i + 1).append("] ").append(title).append("\n");
            sb.append("    链接: ").append(link).append("\n");
            sb.append("    摘要: ").append(snippet).append("\n\n");
        }

        return sb.toString();
    }

    /**
     * 创建错误响应
     */
    private String createErrorResponse(String message) {
        return "搜索错误: " + message;
    }

    /**
     * 创建空结果响应
     */
    private String createEmptyResponse(String query) {
        return "搜索关键词: " + query + "\n未找到相关结果";
    }
}