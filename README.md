# AI 恋爱大师（LoveApp）

基于 Spring AI 的恋爱助手应用，提供多轮对话记忆、RAG 恋爱知识库问答、恋爱报告生成，以及文件下载、网页解析、网络查询、PDF 处理等工具能力。

## 功能模块

- `LoveApp`：核心恋爱助手，支持基础对话、流式输出与恋爱报告生成
- RAG：基于 `src/main/resources/document` 下的恋爱知识库构建向量检索
- 记忆：基于文件的多轮对话记忆持久化
- Tools：下载、文件操作、网络查询、网页解析、PDF 处理、天气查询、终端命令等
- `yupi-ai-mcp-Service`：配套的 MCP 服务子项目

## 配置

1. 复制示例配置并填写自己的密钥：

   ```bash
   cp src/main/resources/application-local.example.yml src/main/resources/application-local.yml
   ```

2. 需要配置的环境变量：

   - `DASHSCOPE_API_KEY`：阿里云灵积模型 API Key
   - `DB_PASSWORD`：本地 MySQL 密码
   - `AMAP_MAPS_API_KEY`：高德地图 API Key（MCP 工具需要）
   - `PEXELS_API_KEY`：Pexels 图片搜索 API Key（MCP 工具需要）

3. 启动应用：

   ```bash
   ./mvnw spring-boot:run
   ```

应用默认端口为 `8123`，接口前缀为 `/api`。

## 安全说明

本仓库不包含任何真实 API Key。请勿将本地的 `application-local.yml` 提交到 Git。
