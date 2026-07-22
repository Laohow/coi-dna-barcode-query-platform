package com.zhangyuchen.coibackend.controller;

import com.zhangyuchen.coibackend.mapper.DatabaseTestMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 数据库连接测试接口。
 *
 * 该接口会真实访问MySQL，并查询五张核心数据表的记录数量。
 */
@RestController
public class DatabaseTestController {

    private final DatabaseTestMapper databaseTestMapper;

    /**
     * Spring Boot 会自动注入 MyBatis Mapper 代理对象。
     */
    public DatabaseTestController(DatabaseTestMapper databaseTestMapper) {
        this.databaseTestMapper = databaseTestMapper;
    }

    /**
     * 浏览器访问：
     * http://localhost:8080/db-test
     */
    @GetMapping("/db-test")
    public Map<String, Object> testDatabaseConnection() {

        Map<String, Object> result = new LinkedHashMap<>();

        // 查询当前实际连接的数据库名称
        String databaseName = databaseTestMapper.findDatabaseName();

        // 查询五张表当前的记录数量
        long taxonomyCount = databaseTestMapper.countTaxonomy();

        long specimenCount = databaseTestMapper.countSpecimen();

        long sequenceCount = databaseTestMapper.countBarcodeSequence();

        long locationCount = databaseTestMapper.countLocation();

        long identificationCount = databaseTestMapper.countIdentification();

        result.put("status", "success");
        result.put("message", "Spring Boot已经成功连接MySQL");
        result.put("database", databaseName);
        result.put("taxonomyCount", taxonomyCount);
        result.put("specimenCount", specimenCount);
        result.put("sequenceCount", sequenceCount);
        result.put("locationCount", locationCount);
        result.put("identificationCount", identificationCount);

        return result;
    }
}
