# Copybook Generator

基于 `Spring Boot` 的本地单机字帖生成系统。

当前仓库已完成 `V1.6` 基线，重点能力包括：
- 文本框输入生成字帖
- `STANDARD` 经典田字格样式
- `COMPACT` 紧凑横线样式
- 字号档位 `SMALL / MEDIUM / LARGE`
- 默认主字库 `layout_engine_chars_visual_center`
- `COMPACT` 英文单词级分组排版
- `TRACE` 临摹模式
- `COPY` 描红模式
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
  layout_engine_chars_visual_center/
  layout_engine_chars/
  transparent_chars/
  dynamic_width_chars_30/
```

其中：
- `layout_engine_chars_visual_center`：`V1.6` 默认主字库
  - 当前素材高度统一为 `350`
  - 在保持统一高度约定的前提下，进一步优化字形视觉中心稳定性
  - `STANDARD` 和 `COMPACT` 默认都从该目录读取字形
- `layout_engine_chars`：`V1.5` 主字库，作为历史兼容素材保留
  - 当前素材高度统一为 `300`
  - `300` 的基准来自主字库中最高字形的高度
  - 各字宽度尽量贴近字形实际宽度，不再强制统一宽度
- `transparent_chars`：`V1` 兼容字库
- `dynamic_width_chars_30`：`V1` 兼容字库

配置见 `src/main/resources/application.yml`：

- `copybook.resource-root`
- `copybook.layout-engine-dir`
- `copybook.use-layout-engine`
- `copybook.standard-dir`
- `copybook.compact-dir`
- `copybook.fallback-enabled`
- `copybook.fallback-font-families`
- `copybook.fallback-cache-dir`
- `copybook.fallback-canvas-height`
- `copybook.fallback-horizontal-padding-ratio`
- `copybook.fallback-baseline-ratio`
- `copybook.fallback-antialias`

当 `copybook.use-layout-engine=true` 时：
- `STANDARD` 和 `COMPACT` 都从 `copybook.layout-engine-dir` 指向的主字库读取字形
- `V1.6` 默认值为 `layout_engine_chars_visual_center`

当 `copybook.use-layout-engine=false` 时：
- `STANDARD -> transparent_chars`
- `COMPACT -> dynamic_width_chars_30`

## Fallback 说明

- `V1.6` 起，主字库未命中时会在字典扫描层尝试 `fallback`
- 中文字符仍优先且仅优先使用当前启用的主字库
- `fallback` 首阶段仅支持英文字母、数字、常见中英文标点
- `fallback` 生成通用透明背景 PNG，并统一缓存到 `generated/fallback-cache`
- `STANDARD / COMPACT / TRACE / COPY` 复用同一套 fallback PNG；`TRACE / COPY` 的深浅差异仍由渲染层 alpha 控制
- `copybook.fallback-font-families` 会按顺序匹配本机真实存在且可显示目标字符的字体族，最终保底使用 `SansSerif`
- `fallback` 的视觉风格依赖本机字体环境，不同操作系统或字体安装状态下可能存在轻微差异

## 功能说明

### 字帖样式

#### STANDARD

- 独立单字布局
- 每字对应一个田字格单元
- 适合逐字观察结构和基础练习

#### COMPACT

- 按真实字宽紧凑排版
- 仅绘制行间横线
- 适合连续练写和较长文本
- 英文按单词级 token 换行，避免逐字母断行
- 英文单词 token 组内使用更紧凑的字距，词内视觉不再等同于词间距

### 练习方式

#### TRACE

- 深色字形
- 适合配合临摹纸使用

#### COPY

- 浅色字形
- 适合直接在打印出的底字上描写

### 字号档位

- 对外提供 `SMALL / MEDIUM / LARGE`
- 默认档位仍为 `MEDIUM`
- `V1.6` 第三轮开始，字号实现为“请求级骨架联动 preset”，会同时影响版式骨架和字形绘制尺寸
- `STANDARD` 通过请求级 `cellSize + paddingRatio` 联动格子大小、分页和格内 draw 占比
- `COMPACT` 通过请求级 `glyphHeight + targetGlyphHeight + lineSpacing + glyphSpacing` 联动行框高度、字距、行距、换行和分页
- `COMPACT` 通过请求级 `verticalAlignOffsetRatio` 推导字形的下边距目标值，顶部留白由固定行框高度自然反推
- 当前请求级 preset 为：
- `STANDARD`
- `SMALL -> cellSize 180, paddingRatio 0.14`
- `MEDIUM -> cellSize 210, paddingRatio 0.13`
- `LARGE -> cellSize 240, paddingRatio 0.12`
- `COMPACT`
- `SMALL -> glyphHeight 165, targetGlyphHeight 130, lineSpacing 14, glyphSpacing 8, latinInnerSpacingAdjust -5, verticalAlignOffsetRatio 0.03`
- `MEDIUM -> glyphHeight 190, targetGlyphHeight 150, lineSpacing 18, glyphSpacing 10, latinInnerSpacingAdjust -5, verticalAlignOffsetRatio 0.035`
- `LARGE -> glyphHeight 215, targetGlyphHeight 170, lineSpacing 23, glyphSpacing 12, latinInnerSpacingAdjust -5, verticalAlignOffsetRatio 0.04`
- 不开放自由数值输入，也不在运行时改写全局配置

### 布局与渲染

`V1.5` 已将布局模型升级为两层语义：

- `slot`：逻辑占位区域
- `draw`：字形实际绘制区域

这使得样式控制权从字库转移到后端，为后续扩展更细粒度的渲染参数打下基础。

## 输出规则

- 单页 `PNG`：下载 `copybook.png`
- 多页 `PNG`：下载 `copybook.zip`
- `PDF`：下载多页 `copybook.pdf`
- `PDF` 页面物理尺寸按标准 `A4` 导出，并将渲染图等比缩放铺入页面

生成结果会保存在项目根目录的：

```text
generated/{taskId}/
```

## 测试

运行全部测试：

```bash
mvn test
```

验收文档：

- `docs/v1-acceptance-checklist.md`
- `docs/v1_5_acceptance_checklist.md`
- `docs/v1_6_acceptance_checklist.md`
- `docs/v1_7_acceptance_checklist.md`

过程方案文档：

- `docs/plans/v1_6/`

## 当前限制

- 中文主字库视觉效果最稳定
- `fallback` 当前只覆盖英数字和常见中英文标点，不扩展到整块 Unicode
- 未命中主字库且不在 fallback 白名单内的字符仍会按缺字跳过
- 仅支持文本框输入，不支持文件上传
- 依赖本地文件系统，不支持分布式部署
- 暂无生成文件清理策略
- 移动端仅基础可用
- 当前描红强度使用固定模式值，未开放更细粒度参数
- 英文标点仍作为独立 token，极端换行下可能悬挂到下一行
- 当前不支持 URL、邮箱、缩写词等复杂英文语义

## 版本状态

### V1

`V1` 已完成基础能力闭环：
- 双样式字帖生成
- 预览、PNG、PDF、缺字处理

### V1.5

`V1.5` 已完成基础架构升级：
- 引入统一主字库 `layout_engine_chars`
- `layout_engine_chars` 采用统一高度 `300`、宽度贴近实际字宽的素材约定
- 布局模型升级为 `slot/draw`
- 渲染支持 `TRACE/COPY`
- 描红浅色化通过渲染层完成

当前版本可以作为后续继续演进 `fallback`、更细粒度描红参数、运行治理的稳定基线。

### V1.6

`V1.6` 已完成产品体验校准与英文排版增强：
- 新增 `SMALL / MEDIUM / LARGE` 三档字号
- 字号升级为请求级骨架联动 preset
- `COMPACT` 支持英文单词级 token 换行
- `COMPACT` 完成字形垂直对齐校准
- fallback、预览、PNG、PDF、ZIP 链路继续稳定
- 默认主字库切换为 `layout_engine_chars_visual_center`
- `layout_engine_chars_visual_center` 采用统一高度 `350`、宽度贴近实际字宽的素材约定，并进一步优化了字形视觉中心稳定性

当前版本可以作为后续继续演进文件治理、描红精细化参数和更复杂英文排版规则的稳定基线。
