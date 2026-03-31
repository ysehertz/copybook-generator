定位
fallback 首阶段目标是补齐英数标点的“可生成性”，保证混排文本不再大面积跳字；不承诺与中文主字库达到完全统一的视觉风格。中文仍以统一主字库layout_engine_chars 为唯一优先来源，fallback 只作为缺字时的第二来源。
1. 首阶段支持的字符范围
建议继续冻结为白名单，不放开整块 Unicode：
- 英文字母：A-Z、a-z
- 数字：0-9
- ASCII 常见标点：. , ; : ! ? ' " ( ) [ ] { } < > - _ / \ @ # % & * + =
- 常见全角标点：，。！？；：、“”‘’（）《》【】—…·
不纳入第一版：
- 中文字符
- 空白、控制字符、格式字符
- 扩展拉丁字母、希腊/西里尔、数学符号大集、Emoji
这样测试面和缓存面都可控，也符合“先补英数标点可生成性”的目标。
2. fallback glyph source 接入类和数据流
核心调整：FallbackGlyphSource 不以 style 作为主资源生成维度，只生成一套通用 fallback glyph。
建议结构：
- 入口仍在 FileSystemDictionaryService.java
- 新增 FallbackGlyphSource
- 新增 Java2dFontFallbackGlyphSource
- 布局继续走 PlaceholderLayoutService.java
- 渲染继续走 CopybookPageImageRenderer.java
建议数据流：
1. scan(request) 按字符遍历输入
2. 先查主字库 DictionaryIndex.findGlyph(character)
3. 主字库未命中时，判断是否属于 fallback 白名单
4. 若命中白名单，调用 FallbackGlyphSource.findGlyph(character)
5. FallbackGlyphSource 返回通用 GlyphResource
    - sourceType = FALLBACK
    - imagePath = fallback 缓存 PNG 路径
    - width/height = fallback 图片原始尺寸
    - style 仍可由上游按当前请求样式填充，但不参与 fallback 图片生成和缓存
      key
6. 后续继续走现有链路：
    - GlyphResource -> ParsedText -> LayoutPlan -> PlacedGlyph -> renderer
这样 STANDARD / COMPACT 不会生成两套 fallback 图片，只在布局阶段根据各自现有 slot/draw 规则缩放同一张 fallback 素材。
3. 技术方案建议
继续推荐：Java2D + 字体族链 + 生成缓存 PNG
不引入第二套静态字库，原因不变：
- 维护成本高
- 会削弱“统一主字库 + 缺字第二来源”的边界
- 现有 renderer 只认 imagePath，PNG 接入最顺
这里补充跨平台字体默认策略：
- copybook.fallback-font-families 支持配置字体族链
- 默认建议按跨平台顺序提供：
    - Windows 倾向：Microsoft YaHei UI, Segoe UI, Arial
    - macOS 倾向：PingFang SC, Helvetica Neue
    - Linux 倾向：Noto Sans CJK SC, Noto Sans, DejaVu Sans
    - 最终保底：SansSerif
实现语义上应是“按配置顺序检测可显示字符的字体，最后必须回落到逻辑字体SansSerif”。
4. 需要新增或调整的配置项
保留精简版，不新增 fallback 专用 padding 配置。
建议新增：
- copybook.fallback-enabled: true
    - fallback 总开关
- copybook.fallback-font-families
    - 可配置字体族链，默认最后必须包含 SansSerif
- copybook.fallback-cache-dir: generated/fallback-cache
    - fallback PNG 缓存目录
- copybook.fallback-canvas-height: 300
    - 与当前主字库高度基准对齐
- copybook.fallback-horizontal-padding-ratio
    - fallback 原始图片左右留白比例
- copybook.fallback-baseline-ratio
    - 基线落点比例
- copybook.fallback-antialias: true
    - 是否启用抗锯齿，便于测试和渲染一致性控制
明确不新增：
- fallback-standard-padding-ratio
- fallback-compact-padding-ratio
V1.6 第一版保持 slot/draw 主逻辑统一，不按 fallback 另开布局参数分支。
5. fallback-cache-dir 的缓存 key、复用策略和目录边界
这个点需要明确，否则实现时容易发散。
缓存 key 建议包含“会影响像素结果的最小必要参数”，但不包含 style：
- character
- 命中的实际字体名
- fallback-canvas-height
- fallback-horizontal-padding-ratio
- fallback-baseline-ratio
- 抗锯齿开关
- 渲染版本号或固定 schema version
可序列化为稳定字符串后取 hash，再生成文件名。建议形式：
- 文件名：{hash}.png
- 可选旁路索引：{hash}.meta 或内存映射，用于调试时还原字符和字体信息
复用策略：
- 同一 key 命中时直接复用现有 PNG
- 单次进程内可加内存缓存，避免反复读盘
- 不按 STANDARD/COMPACT 分 cache
- 不按 TRACE/COPY 分 cache，因为明暗变化在 renderer 层完成
目录边界：
- 仅写入 copybook.fallback-cache-dir
- 该目录只承载 fallback 临时字形缓存，不扩展成通用任务文件清理系统
- 不在本次设计中引入自动清理、TTL、LRU、后台回收
- 任务导出目录与 fallback cache 目录分离，避免误删和职责混淆
6. fallback glyph 度量规则
这一段建议直接写进设计文档，作为实现约束。
建议规则如下：
- 画布高度
    - 固定使用 fallback-canvas-height
    - V1.6 第一版默认 300
    - 目标是与统一主字库高度基准对齐，方便布局层按现有规则缩放
- 透明背景
    - 输出 PNG 必须为透明背景 ARGB
    - 只绘制字形，不填充白底
    - 这样 TRACE/COPY 和页面背景保持现有渲染逻辑不变
- 左右留白
    - 先根据字体度量得到字形墨迹边界
    - 再在左右各补固定比例留白
    - 留白由 fallback-horizontal-padding-ratio * canvasHeight 换算，取整后
      至少为 1px
    - 这样标点和细字不会过度贴边，COMPACT 的宽度也仍可控
- 基线
    - 文本绘制基线按 fallback-baseline-ratio * canvasHeight 计算
    - 默认应使大写字母、数字、常见标点的视觉重心居中偏下，避免整体上飘
    - 基线是统一规则，不按字符类别分支
- 导出 PNG 尺寸
    - 高度固定为 fallback-canvas-height
    - 宽度由“字形可见边界 + 左右留白”确定
    - 最终宽度至少为 1px
    - 不强制等宽，不补成方块图
    - 保存到缓存目录后，GlyphResource.width/height 直接取该 PNG 的真实尺寸
- 与布局关系
    - STANDARD 下仍由现有 calculateStandardDrawBounds(...) 决定 draw 区域
    - COMPACT 下仍由现有 calculateCompactBounds(...) 决定 slot 宽度和换行
    - fallback 不单独改写 slot/draw 公式，只提供稳定原始度量
7. 自动化测试清单
在现有 CopybookLayoutWorkflowTest.java 方向上，建议补这些测试：
- 字典优先级
    - 主字库命中时，绝不走 fallback
    - 主字库缺失且字符在白名单内时，返回 FALLBACK
    - 主字库缺失且字符不在白名单内时，仍进入 missingChars
- 资源复用
    - 同一字符、同一字体、同一 fallback 参数命中相同缓存 key
    - STANDARD 与 COMPACT 对同一字符复用同一张 fallback PNG
    - TRACE 与 COPY 复用同一张 fallback PNG
- 度量稳定性
    - fallback 输出图片高度固定为 300
    - 图片背景透明
    - width/height 能正确回填到 GlyphResource
    - 标点类字符宽度明显小于字母/数字，不退化为统一宽度
- 布局回归
    - STANDARD 下 fallback glyph 的 draw 始终在 slot 内
    - COMPACT 下 fallback glyph 的 slotWidth 随真实宽度变化
    - 中英数标点混排时换行、分页稳定
    - x/y/width/height 与 draw* 兼容映射不变
- 渲染与导出
    - fallback glyph 在 TRACE/COPY 下有明显深浅差异
    - fallback glyph 可进入预览 PNG
    - 多页 ZIP、PDF 导出不回退
- 基线回归
    - 中文-only 输入与 V1.5 基线结果一致
    - 混排输入中，中文走主字库，英数标点走 fallback，不互相干扰
    - “主字库字 + fallback 字 + 不支持字符”混合时，缺字统计正确