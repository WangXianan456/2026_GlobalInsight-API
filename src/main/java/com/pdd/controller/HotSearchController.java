package com.pdd.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin // 允许跨域，这是大厂前后端分离开发的标配
public class HotSearchController {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("/hot-words")
    public Map<String, Object> getRealtimeHotSearch() {
        Map<String, Object> response = new HashMap<>();

        // 核心：对应我们在 Flink HotSearchRedisMapper 中定义的 Key
        // 大 Key: GLOBAL_INSIGHT_REPORT, 小 Field: last_hot_search_result
        Object data = redisTemplate.opsForHash().get("GLOBAL_INSIGHT_REPORT", "last_hot_search_result");

        if (data != null) {
            response.put("status", "success");
            response.put("data", data.toString());
            response.put("update_ts", System.currentTimeMillis());
        } else {
            response.put("status", "empty");
            response.put("message", "实时计算引擎正在冷启动，请稍后刷新...");
        }

        return response;
    }
}