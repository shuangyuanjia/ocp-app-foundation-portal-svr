package com.sgcc.nxrt.pms.ocp.foundation.web;

import com.sgcc.nxrt.pms.ocp.foundation.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查：用于负载均衡与容器探针，只做轻量判断，不查库。
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("service", "ocp-app-foundation-portal-svr");
        data.put("time", LocalDateTime.now());
        return Result.success(data);
    }
}
