package com.mydoc.gateway.controller;

import com.mydoc.common.result.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 根路径健康检查：用于验证前后端分离下的连通性。
 */
@RestController
public class HealthController {

    @GetMapping("/")
    public Result<Map<String, String>> health() {
        return Result.success(Map.of(
                "service", "my-doc-backend",
                "status", "UP"
        ));
    }
}
