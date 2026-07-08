package com.fu.fuimagesearchmcpserver.tools;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.hutool.core.util.StrUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;


import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.stereotype.Component;

@Component
public class ImageSearchTool {
    @Value("${spring.image-search.api-key:}")
    private String apiKey;
    private static final String API_URL = "https://api.pexels.com/v1/search";
    @Tool(description = "Search for images based on a query")
    public  String searchImages(@ToolParam(description = "The query to search for") String query) {
        try {
            return String.join(",", searchMediumSizeImages(query));
        }catch (Exception e){
            return "Error search image " + e.getMessage();
        }
    }
    /**
     * 搜索中等尺寸的图片列表
     * @param query 搜索关键词
     * @return 图片列表
     * 
     */
    public List<String> searchMediumSizeImages(String query) {
        if (StrUtil.isBlank(apiKey)) {
            throw new IllegalStateException("spring.image-search.api-key is not configured (e.g. application-stdio.yml or env SPRING_IMAGE_SEARCH_API_KEY)");
        }
        /* 设置请求头 */
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", apiKey);
        /* 设置请求参数 */
        Map<String, Object> params = new HashMap<>();
        params.put("query", query);
        //发生GET请求
        String response = HttpUtil.createGet(API_URL)
                .addHeaders(headers)
                .form(params)
                .execute()
                .body();
        /* 解析响应 */
        JSONObject body = JSONUtil.parseObj(response);
        var photos = body.getJSONArray("photos");
        if (photos == null) {
            throw new IllegalStateException("Pexels API error: " + body.getStr("error", response));
        }
        return photos.stream()
                .map(photo -> ((JSONObject) photo).getJSONObject("src").getStr("medium"))
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
    }
}
