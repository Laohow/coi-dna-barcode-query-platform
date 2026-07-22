# COI DNA 条形码数据库查询平台（初期检查版）

这是项目的早期阶段版本，仅完成 BOLD 数据整理、MySQL 数据库存储与样本查询功能。

## 当前已完成功能

- 导入并保存 BOLD COI-5P 数据；
- 数据库总体统计；
- 样本分页浏览；
- 按物种、属、科或 Process ID 搜索；
- 查看样本分类、地点和 DNA 序列详情；
- Spring Boot + MySQL + Vue 3 前后端联调。

## 项目目录

```text
backend/    Spring Boot 后端
frontend/   Vue 3 前端
data/       BOLD 原始数据
database/   MySQL 数据库备份
scripts/    环境检查、数据库初始化和启停脚本
docs/       设计说明
```

## 运行环境

- JDK 21
- Maven 3.9+
- Node.js 20+
- MySQL 8

## 第一次运行

1. 解压项目，不要直接在压缩包中运行。
2. 确保 MySQL 服务已经启动。
3. 复制 `scripts/local-config.example.ps1`，改名为 `scripts/local-config.ps1`。
4. 在 `local-config.ps1` 中填写本机 MySQL 用户名和密码。
5. 依次运行：

```text
scripts\check-environment.cmd
scripts\setup-database.cmd
scripts\start-dev.cmd
```

6. 浏览器打开 `http://localhost:5174`。

本检查版使用独立端口：前端 `5174`、后端 `8081`，不会与其他版本串台。

停止项目：

```text
scripts\stop-dev.cmd
```

## 使用 IDEA 开发

用 IDEA Ultimate 打开项目根目录。若后端未自动识别，右键 `backend/pom.xml`，选择 `Add as Maven Project`。完整网页运行时，后端和前端都需要启动；也可以直接在 IDEA 终端执行 `scripts\start-dev.cmd`。
