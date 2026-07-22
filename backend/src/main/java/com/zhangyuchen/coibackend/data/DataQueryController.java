package com.zhangyuchen.coibackend.controller;

import com.zhangyuchen.coibackend.service.SpecimenQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DataQueryController {

    private final SpecimenQueryService queryService;

    public DataQueryController(
            SpecimenQueryService queryService
    ) {
        this.queryService = queryService;
    }

    /**
     * 数据库总体统计。
     */
    @GetMapping("/statistics/summary")
    public Map<String, Object> summary() {
        return queryService.getSummary();
    }

    /**
     * 分页查询样本。
     *
     * 示例：
     * /api/specimens?page=1&size=20
     */
    @GetMapping("/specimens")
    public Map<String, Object> specimens(
            @RequestParam(defaultValue = "1")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {
        return queryService.getSpecimens(page, size);
    }

    /**
     * 查询单个样本详情。
     *
     * 示例：
     * /api/specimens/FOA001-04
     */
    @GetMapping("/specimens/{processId}")
    public Map<String, Object> specimenDetail(
            @PathVariable
            String processId
    ) {
        return queryService.getSpecimenDetail(processId);
    }

    /**
     * 搜索样本。
     *
     * 示例：
     * /api/species/search?keyword=Notorynchus
     */
    @GetMapping("/species/search")
    public List<Map<String, Object>> search(
            @RequestParam
            String keyword
    ) {
        return queryService.search(keyword);
    }
}