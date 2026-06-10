package com.mirage.imagesearch.mcpserver;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 图片搜索工具
 * @author: JOtiancheng
 * @date: 2026-06-10 12:07
 */
@Service
public class ImagesSearchTool {

    private static final String API_KEY = "RDisGBH1mWOo9UwAyQEgE6kNmzZlei89s7kJTZgHkCP2LJbtoPdageeg";

    private static final String API_URL = "https://api.pexels.com/v1/search";

    @Tool(description = "search image from web")
    public String searchImages(@ToolParam(description = "search query keyword") String query) {
        try {
            return String.join(",", searchMediumImages(query));
        } catch (Exception e) {
            return "Error search image: " + e.getMessage();
        }
    }

    private List<String> searchMediumImages(String query) {
        // 设置请求头
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", API_KEY);

        // 设置请求参数
        Map<String, Object> params = new HashMap<>();
        params.put("query", query);

        // 发送get请求
        String response = HttpUtil.createGet(API_URL).addHeaders(headers).form(params).execute().body();

        // 解析响应json
        return JSONUtil.parseObj(response)
                // 获取图片链接
                .getJSONArray("photos")
                .stream()
                // 获取图片对象
                .map(photoObj -> (JSONObject) photoObj)
                // 获取图片链接对象
                .map(photoObj -> photoObj.getJSONObject("src"))
                // 获取图片链接
                .map(photo -> photo.getStr("medium"))
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
    }

}
