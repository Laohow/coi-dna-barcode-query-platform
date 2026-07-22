# 初期版本架构说明

## 功能边界

本版本用于数据库建设和参考数据查询。

```text
浏览器
  ↓
Vue 3 查询页面（5174）
  ↓ /api
Spring Boot 查询接口（8081）
  ↓ JDBC
MySQL coi_database
```

## 后端核心

- `DataQueryController`：统计、分页、详情和搜索接口；
- `SpecimenQueryService`：执行查询 SQL 并整理返回数据；
- `BoldDataReader`：读取 BOLD TSV；
- `BoldImportService`：将 BOLD 数据导入 MySQL；
- `BoldImportController`：提供数据导入入口。

## 数据表

- `taxonomy`：分类学信息；
- `specimen`：样本信息；
- `barcode_sequence`：COI 序列；
- `location`：采集地点；
- `identification`：BOLD 原始鉴定信息。

## 查询接口

- `GET /api/statistics/summary`
- `GET /api/specimens?page=1&size=10`
- `GET /api/specimens/{processId}`
- `GET /api/species/search?keyword=...`
