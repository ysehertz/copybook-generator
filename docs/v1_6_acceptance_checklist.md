# V1.6 验收清单

## 功能验收项

- 默认启用统一主字库 `layout_engine_chars_visual_center`，素材统一高度为 `350`。
- 主字库缺字时可对英数字和常见中英文标点走 `fallback`。
- 页面支持 `SMALL / MEDIUM / LARGE` 三档字号，默认 `MEDIUM`。
- `STANDARD` 下字号会同步影响格子尺寸与格内字形占比。
- `COMPACT` 下字号会同步影响行框高度、目标字高、字距、行距和分页。
- `COMPACT` 下英文按单词级 token 换行，不再默认逐字母断行。
- 超长英文单词在空行放不下时可兜底拆分，不会死循环。
- `COMPACT` 下字形垂直位置已切换为下边距目标值推导，固定行框高度下视觉位置更稳定。
- `TRACE` 与 `COPY` 在三档字号下均可正常生成。
- 多页预览、PNG、PDF、ZIP 下载链路不回退。
- `PDF` 导出物理页面尺寸为标准 `A4`，打印时不再放大超出 `A4`。

## 已覆盖自动化测试项

- `fallback` 白名单、字体族链、缓存复用、透明背景与缺字统计。
- 请求级字号 preset 解析稳定，且不会串值污染。
- `STANDARD` 下不同字号的 `cellSize`、列数、页数与 draw 缩放联动稳定。
- `COMPACT` 下不同字号的 `glyphHeight`、`targetGlyphHeight`、`lineSpacing`、`glyphSpacing` 联动稳定。
- `COMPACT` 下 `verticalAlignOffsetRatio` 会参与下边距目标值推导，draw 相对旧居中值小幅下移且不越界。
- `COMPACT` 下英文 token 分组、整词换行、超长单词兜底拆分稳定。
- 中英数标点混排下，fallback 与主字库共存时布局与导出链路不回退。
- `TRACE / COPY`、预览、ZIP、PDF 在 `STANDARD / COMPACT` 三档字号下保持稳定。
- `PDF` MediaBox 已断言为标准 `A4` point 尺寸，且图片绘制区域不越界。
- 控制器与模板已覆盖字号字段默认值、提交回显、校验失败回显和结果区显示。

## 需手工确认项

- `MEDIUM` 是否达到当前产品认可的“正常大小”。
- `STANDARD` 下田字格与字形是否同步缩小，不再显空。
- `COMPACT` 下行框高度与行间距是否同步收紧，不再显松。
- `COMPACT` 下字形是否不再贴近上横线，整体垂直位置是否自然。
- `COPY` 模式下小字号是否仍然清楚可描。
- 中英数标点混排时，英文单词级换行观感是否符合预期。

## 当前已知限制

- `fallback` 视觉风格仍依赖本机字体环境。
- 历史主字库 `layout_engine_chars` 仍保留在资源目录中，但不再作为 `V1.6` 默认主字库口径。
- 英文标点当前仍作为独立 token，极端换行下可能悬挂到下一行。
- 当前不支持 URL、邮箱、缩写词等复杂英文语义。
- 暂无生成文件清理策略。
- 当前描红强度未开放更细粒度用户参数。
- 移动端仅基础可用。

## 结论口径

满足以下条件即可认为 `V1.6` 收口完成：

- fallback、字号、英文单词分组和 `COMPACT` 垂直对齐四项能力同时成立。
- `STANDARD / COMPACT`、`TRACE / COPY`、预览、PNG、PDF、ZIP 均无明显回退。
- 默认 `MEDIUM` 观感已达到产品可接受区间。
