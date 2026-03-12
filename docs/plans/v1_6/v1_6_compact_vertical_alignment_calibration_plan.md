# V1.6 COMPACT 字形垂直对齐校准方案

## 定位

本方案只处理 `COMPACT` 模式下的字形垂直对齐问题。

已确认问题是：

- 字形距离上方横线过近
- 字形距离下方横线过远

目标是：

- 让字形在横线格中的上下留白更自然
- 保持当前 `slot / draw` 架构不变
- 不改页面尺寸、页边距、导出协议
- 不破坏 `TRACE / COPY`、fallback、PNG / ZIP / PDF 主链路
- 优先通过请求级参数或 preset 解决，不直接改运行时全局配置

## 1. 当前为什么会“上紧下松”

## 1.1 当前 COMPACT 的纵向放置方式

当前 `COMPACT` 的核心纵向计算是：

- `slotHeight = glyphHeight`
- `targetDrawHeight = min(requestTargetHeight, maxDrawHeight)`
- `drawY = slotY + ((slotHeight - targetDrawHeight) / 2)`

这意味着当前是把 `draw` 在 `slot` 内做“几何居中”。

## 1.2 几何居中不等于视觉居中

当前问题的根因，不是数学算错，而是“几何中心”和“视觉中心”不一致。

对汉字和 fallback 字形来说：

- 字形真实视觉重心通常偏上
- 下部常带更多空白
- 以整张 PNG 边界做居中时，结果往往是上方显得更挤、下方显得更松

所以即使 `drawY` 公式在几何上居中，视觉上仍会出现：

- 上边距偏小
- 下边距偏大

## 1.3 当前主字库与 fallback 会共同放大这个问题

中文主字库：

- 当前布局只使用 `GlyphResource.width/height`
- 不知道字形内容在 PNG 内部的真实上边空白和下边空白
- 因此只能按整个 bounding box 做等比缩放和几何居中

fallback：

- fallback 图片在生成时使用了固定 `fallbackBaselineRatio`
- 这会让 fallback PNG 自带一套基线偏置
- 后续进入 `COMPACT` 布局后，又再次按整张图做几何居中

因此两类字形虽然来源不同，但都会朝“上紧下松”的方向偏。

## 1.4 当前问题不是 glyphHeight / targetGlyphHeight / lineSpacing 本身的主问题

这次问题的本质不是：

- 行框太高
- 目标字高太大
- 行距太大

这些参数会影响整体观感，但“上紧下松”的直接成因仍是：

- 当前缺少独立的垂直对齐偏移语义

所以本次不建议靠继续压 `glyphHeight` 或 `lineSpacing` 来间接修正垂直位置。

## 2. 新的垂直对齐方案

## 2.1 方案结论

建议在 `COMPACT` 请求级 preset 中新增“垂直对齐偏移”参数，用它替代纯几何居中。

推荐思路：

- 保留现有 `slotHeight`、`targetGlyphHeight`、`lineSpacing`、`glyphSpacing`
- 在此基础上新增一个专门控制 `drawY` 的请求级参数
- `drawY` 计算从“纯居中”改为“居中 + 受控纵向偏移”

## 2.2 推荐新增参数

建议在 `CompactFontSizePreset` 中新增至少一个字段：

- `verticalAlignOffsetRatio`

推荐语义：

- 以 `slotHeight` 为参考的纵向偏移比例
- 正值表示字形整体下移
- 负值表示字形整体上移

推荐计算方式：

- `baseDrawY = slotY + ((slotHeight - drawHeight) / 2)`
- `offsetY = round(slotHeight * verticalAlignOffsetRatio)`
- `drawY = clamp(baseDrawY + offsetY, slotTopSafe, slotBottomSafe)`

这里的核心就是：

- 不再把“视觉校准”混进 `targetGlyphHeight`
- 用单独的请求级对齐参数表达

## 2.3 为什么优先选 ratio 而不是固定像素

优先推荐比例字段，而不是固定像素值，原因是：

- `COMPACT` 第三轮字号已经联动 `glyphHeight`
- 不同字号下 slot 高度不同
- 若使用固定像素偏移，小字号和大字号会产生不同比例的视觉效果

使用 ratio 的好处：

- `SMALL / MEDIUM / LARGE` 可共享同一语义
- 可以按字号 preset 分别微调
- 后续若再调 `glyphHeight`，偏移不会失控

## 2.4 是否只需要一个参数

首版建议：先只加一个请求级纵向偏移参数即可。

不建议首版同时引入：

- 顶部 padding ratio
- 底部 padding ratio
- baseline ratio
- optical center ratio

原因：

- 当前问题是“整体偏上”，不是复杂多因素失真
- 一个受控的纵向偏移已经足以校准
- 参数越多，测试和人工调校越难

因此建议首版收敛为：

- `verticalAlignOffsetRatio`

## 3. 应如何通过请求级参数或 preset 表达

## 3.1 推荐字段设计

建议扩展现有 `CompactFontSizePreset`：

- `glyphHeight`
- `targetGlyphHeight`
- `lineSpacing`
- `glyphSpacing`
- `verticalAlignOffsetRatio`

必要时可额外预留：

- `minTopPadding`
- `minBottomPadding`

但首版建议只做 `verticalAlignOffsetRatio`。

## 3.2 推荐默认策略

建议每个字号档位都能配置自己的纵向偏移，但第一版可以先给一组统一方向的小幅下移值。

例如概念上：

- `SMALL`：轻微下移
- `MEDIUM`：轻微下移
- `LARGE`：轻微下移

具体数值不应在方案阶段拍死为最终产品值，但建议范围是：

- 小幅正偏移
- 量级约为 `slotHeight` 的 `2% ~ 6%`

原因：

- 当前问题是“上紧下松”，修正方向应是整体下移
- 偏移过大容易造成下贴线

## 3.3 实现公式建议

推荐把 `COMPACT` 的 `drawY` 从：

- `slotY + ((slotHeight - drawHeight) / 2)`

升级为：

1. 先算几何居中的 `baseDrawY`
2. 再叠加请求级 `offsetY`
3. 最后做安全裁剪

推荐公式：

```text
baseDrawY = slotY + ((slotHeight - drawHeight) / 2)
offsetY = round(slotHeight * verticalAlignOffsetRatio)
drawY = baseDrawY + offsetY
```

再增加安全保护：

- `drawY >= slotY`
- `drawY + drawHeight <= slotY + slotHeight`

如果要保留顶部和底部最小安全留白，也建议通过统一 clamp 完成，而不是改页面协议。

## 4. 中文主字库与 fallback 是否共用同一套垂直规则

## 4.1 结论

建议：

- 中文主字库与 fallback 共用同一套 `COMPACT` 请求级垂直对齐规则

## 4.2 原因

原因有三点：

1. 当前 `TRACE / COPY`、fallback、主字库都共用同一条布局主链路
2. 若主字库和 fallback 分别引入不同的 `drawY` 逻辑，会立刻产生混排不一致
3. 当前产品目标是“横线格中的整体视觉位置更自然”，不是“按来源分叉”

因此建议：

- 请求级 `verticalAlignOffsetRatio` 统一作用于所有 `COMPACT` glyph

## 4.3 但要承认 fallback 的残余差异

虽然共用一套布局规则是对的，但仍要说明：

- fallback PNG 在生成阶段已经带有自己的 baseline 偏置
- 所以即使布局层统一下移，fallback 与主字库仍可能存在轻微视觉差异

这属于现阶段可接受结果。

如果未来仍不满意，再考虑第二阶段：

- 调整 fallback 生成参数
- 或给 glyph 增加更细粒度的内容边界信息

但这不属于本次范围。

## 5. 这项调整对 glyphHeight、targetGlyphHeight、lineSpacing 的影响

## 5.1 对 glyphHeight 的影响

建议结论：

- 本次不要求改 `glyphHeight`

原因：

- `glyphHeight` 决定 slot 高度骨架
- 当前问题不是骨架高度本身，而是 draw 在 slot 内的位置

除非人工验证证明：

- 纵向偏移校准后仍显著不自然

否则不建议这轮同时改 `glyphHeight`。

## 5.2 对 targetGlyphHeight 的影响

建议结论：

- 本次不要求改 `targetGlyphHeight`

原因：

- `targetGlyphHeight` 控制字形大小
- 当前问题不是字高，而是位置

若同时改大小和位置，会难以判断效果来源。

## 5.3 对 lineSpacing 的影响

建议结论：

- 本次不要求改 `lineSpacing`

原因：

- `lineSpacing` 决定行与行之间的节奏
- 当前问题是单行内部的上下留白分布

这与行间距不是一回事。

## 5.4 总结

本次校准建议保持：

- `glyphHeight` 不变
- `targetGlyphHeight` 不变
- `lineSpacing` 不变

只新增并调试：

- `verticalAlignOffsetRatio`

这样最符合“优先通过请求级参数解决”的边界，也最容易定位效果。

## 6. 自动化测试清单

## 6.1 参数映射测试

- `COMPACT` 请求级 preset 能解析出 `verticalAlignOffsetRatio`
- 默认字号 `MEDIUM` 下能得到稳定的请求级垂直偏移值
- `SMALL / MEDIUM / LARGE` 不串档

## 6.2 布局计算测试

- 相同 glyph、相同字号下，引入偏移后 `drawY` 相比纯居中发生预期方向变化
- `drawY` 下移后仍满足：
  - `drawY >= slotY`
  - `drawY + drawHeight <= slotBottom`
- 不同字号下，`drawY` 偏移量能随 `slotHeight` 按比例变化

## 6.3 回归测试

- `slotHeight` 不因本次垂直对齐校准而意外变化
- `drawHeight` 不因本次垂直对齐校准而意外变化
- `slotWidth` 与换行逻辑不因本次垂直对齐校准而意外变化
- 分页页数不因本次只做垂直对齐校准而意外变化

## 6.4 fallback 测试

- fallback glyph 在 `COMPACT` 下仍使用同一套纵向偏移规则
- 中英数标点混排时，fallback 不越出 slot
- fallback 字形在三档字号下仍可生成

## 6.5 TRACE / COPY 与导出回归

- `TRACE / COPY` 在引入垂直对齐偏移后不回退
- 单页 PNG 正常
- 多页 ZIP 正常
- 多页 PDF 正常

## 6.6 建议的断言形式

自动化测试不建议直接断“看起来更自然”，而建议断：

- `drawY` 相对纯居中值增加了预期偏移
- `topPadding` 大于旧实现
- `bottomPadding` 小于旧实现
- 二者差距比旧实现更小

也就是说，建议把“上紧下松改善”转成可量化断言：

- `newTopPadding > oldTopPadding`
- `newBottomPadding < oldBottomPadding`
- `abs(newBottomPadding - newTopPadding) < abs(oldBottomPadding - oldTopPadding)`

## 7. 人工验收清单

## 7.1 单字视觉位置

重点看：

- 字形是否不再贴近上方横线
- 下方留白是否不再明显过大
- 整体是否更接近横线格中部略偏下的自然练写位置

## 7.2 混排场景

重点看：

- 中文-only
- 中英混排
- 数字
- 常见标点

关注：

- 混排时不同来源 glyph 的纵向位置是否仍协调

## 7.3 TRACE / COPY 可读性

重点看：

- `TRACE` 下更自然的垂直位置是否提升临摹观感
- `COPY` 下小字号和浅色字形是否仍清楚

## 7.4 三档字号

重点看：

- `SMALL / MEDIUM / LARGE` 三档下都没有出现新的贴线或下沉过度
- 大字号不会因下移而接近下方横线
- 小字号不会因下移不足而仍显偏上

## 8. 结论

本次 `COMPACT` 垂直对齐问题的根因是：

- 当前布局仅按几何居中放置 `draw`
- 缺少独立的请求级垂直对齐参数

推荐方案是：

- 在 `CompactFontSizePreset` 中新增 `verticalAlignOffsetRatio`
- `drawY` 由“纯居中”改为“居中 + 请求级纵向偏移”
- 中文主字库与 fallback 共用同一套布局偏移规则
- 本轮不改 `glyphHeight`、`targetGlyphHeight`、`lineSpacing`

这样可以在不破坏现有 `slot / draw`、fallback、`TRACE / COPY` 和导出链路的前提下，以最小侵入方式把 `COMPACT` 的字形垂直位置调回更自然的视觉区间。
