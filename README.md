# Copybook Generator

基于 `Spring Boot` 的本地单机字帖生成系统。

当前 `V1` 已支持：
- 文本框输入生成字帖
- `STANDARD` 经典田字格样式
- `COMPACT` 紧凑横线样式
- `PNG` 导出
- `PDF` 导出
- 浏览器内多页预览
- 缺字提示与跳过处理

## 运行环境

- `Java 17`
- `Maven 3.9+`

## 启动方式

```bash
mvn spring-boot:run
```

启动后访问：

```text
http://localhost:8080/
```

## 字库目录

当前项目默认从项目根目录读取字库资源：

```text
resource/
  transparent_chars/
  dynamic_width_chars_30/
```

配置见 `src/main/resources/application.yml`：

- `copybook.resource-root`
- `copybook.standard-dir`
- `copybook.compact-dir`

## 功能说明

### STANDARD

- 使用 `transparent_chars`
- 单字独立布局
- 每字对应田字格单元
- 适合经典逐字练习

### COMPACT

- 使用 `dynamic_width_chars_30`
- 按字形真实宽度紧凑排版
- 仅绘制行间横线
- 适合连续书写练习

## 输出规则

- 单页 `PNG`：下载 `copybook.png`
- 多页 `PNG`：下载 `copybook.zip`
- `PDF`：下载多页 `copybook.pdf`

生成结果会保存在项目根目录的：

```text
generated/{taskId}/
```

## 当前限制

- 当前只保证中文字库工作
- 英文、数字、标点及未入库字符会按缺字跳过
- 仅支持文本框输入，不支持文件上传
- 依赖本地文件系统，不支持分布式部署
- 暂无生成文件清理策略
- 移动端仅基础可用

## 测试

运行全部测试：

```bash
mvn test
```

`V1` 验收清单见：

- `docs/v1-acceptance-checklist.md`

## V1 状态

当前版本已完成 `V1` 范围内的开发与测试收口，可作为本地演示和继续迭代的基线版本。
