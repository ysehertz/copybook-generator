# V1.6 字号模型方案

## 定位

`V1.6` 的“字号”对外是用户可理解的练字大小选择，对内是布局层使用的“字形绘制尺寸档位”。

它不等同于传统排版中的 `font-size`，也不直接修改字库素材；本质上是把用户选择的字号档位，映射为 `STANDARD / COMPACT` 两套布局中的 `draw` 尺寸参数。

本方案延续 [docs/v1_6_planning.md](/D:/code/java/copybook-generator/docs/v1_6_planning.md) 的边界：

- 只开放离散档位，不做自由数值输入
- `MEDIUM` 为默认档位，视觉上对应当前 `V1.5`
- 不改变页面尺寸、页边距、导出协议
- `slot / draw` 语义保持清晰

## 1. SMALL / MEDIUM / LARGE 参数建议

建议把字号抽象为统一枚举 `SMALL / MEDIUM / LARGE`，但不要求两种样式使用同一组内部参数。

### 1.1 用户语义

- `SMALL`：字更收，单页可容纳更多内容
- `MEDIUM`：默认档位，对齐当前稳定视觉
- `LARGE`：字更满，更强调单字观察和临摹感

### 1.2 STANDARD 参数建议

`STANDARD` 应保持 `slot` 不变，只通过 `draw` 占比控制视觉字号。建议继续以 `standardPaddingRatio` 作为主参数。

| 档位 | 建议参数 | 对应 draw 占 slot 的近似比例 | 说明 |
| --- | --- | --- | --- |
| `SMALL` | `standardPaddingRatio = 0.18` | `64%` | 字更收，四边留白明显，适合长文本 |
| `MEDIUM` | `standardPaddingRatio = 0.12` | `76%` | 对齐当前 V1.5 默认效果 |
| `LARGE` | `standardPaddingRatio = 0.08` | `84%` | 字更满，但仍保留安全留白 |

说明：

- 上表比例按 `1 - 2 * paddingRatio` 近似理解，实际仍以等比缩放后的 `drawWidth / drawHeight` 为准
- 不建议把 `LARGE` 推到 `0.05` 以下，否则标点、fallback 细字、长横向字形更容易出现贴边风险

### 1.3 COMPACT 参数建议

`COMPACT` 的字号应主要映射到目标字高，即 `compactTargetGlyphHeight`。首版不建议直接改 `compactGlyphHeight`，避免一档字号同时改动过多分页变量。

| 档位 | 建议参数 | 相对当前 | 说明 |
| --- | --- | --- | --- |
| `SMALL` | `compactTargetGlyphHeight = 270` | `-10%` | 单字更紧凑，单行容纳更多字符 |
| `MEDIUM` | `compactTargetGlyphHeight = 300` | 基线 | 对齐当前 V1.5 / V1.6 规划默认值 |
| `LARGE` | `compactTargetGlyphHeight = 322` | `+7.3%` | 取当前公式下的有效上限，避免进入静默截断 |

补充建议：

- `compactPaddingRatio` 第一版维持 `0.04` 不变
- `compactGlyphSpacing` 与 `compactLineSpacing` 第一版默认不跟随字号改动，只在极端视觉测试不通过时再做联动
- 基于当前 `compactGlyphHeight = 350`、`compactPaddingRatio = 0.04`，现有公式中的有效 `maxDrawHeight = 350 - 2 * round(350 * 0.04) = 322`
- 因此 `LARGE` 应直接取 `322`，不再给出 `323+` 这类会被 `Math.min(..., maxDrawHeight)` 静默截断的目标值
- `LARGE` 不建议再向上扩张，也不建议为了放大字号去联动 `compactGlyphHeight` 或 `compactPaddingRatio`

## 2. STANDARD 和 COMPACT 各自的映射规则

## 2.1 统一映射原则

建议引入一层“字号档位 -> 样式参数”的显式映射，不让页面直接操作底层布局数值。

推荐流程：

1. 页面提交 `fontSizeLevel`
2. 后端按 `style + fontSizeLevel` 解析为布局参数
3. 布局层继续只消费具体参数，不感知页面文案

这样可以同时满足：

- 对外暴露稳定的用户概念
- 对内保持 `STANDARD / COMPACT` 的独立公式
- 后续若要微调某一档参数，不需要改页面协议

## 2.2 STANDARD 映射规则

`STANDARD` 建议按“固定 `slot`，缩放 `draw`”处理。

规则：

- `slotWidth / slotHeight` 固定使用当前 `standardCellSize`
- 字号档位仅影响 `standardPaddingRatio`
- `draw` 仍按现有字形原始宽高等比缩放
- `x / y / width / height` 继续作为 `draw*` 的兼容映射，不新增第二套坐标语义

设计理由：

- 田字格本质上强调格线稳定，字号变化应该表现为“字在格内更满或更收”
- 这样不会改变每行列数、每页行数和分页逻辑
- 默认能最大化复用当前 `STANDARD` 的稳定性

## 2.3 COMPACT 映射规则

`COMPACT` 建议按“固定行高语义，调整目标字高”处理。

规则：

- `slotHeight` 继续使用当前 `compactGlyphHeight`
- 字号档位主参数为 `compactTargetGlyphHeight`
- `drawWidth` 继续按字形原始宽高等比计算
- `slotWidth` 继续由 `drawWidth + padding` 推导
- 行内容量、换行、分页自然随 `slotWidth` 变化而联动

第一版明确不做：

- 不让字号直接修改页面宽高
- 不让字号直接修改页边距
- 不开放“手输目标字高”
- 不为 `STANDARD` 和 `COMPACT` 暴露不同的用户级字号名称

## 2.4 是否联动 spacing

建议结论：第一版不默认联动，保留为校准开关。

原因：

- 当前 `COMPACT` 已经会因 `slotWidth` 变化自然影响每行容量
- 如果字号同时联动 `targetHeight + glyphSpacing + lineSpacing`，测试维度会明显膨胀
- 先把主效应收敛到“字形绘制尺寸”本身，更容易验证问题来源

保留的升级策略：

- 若 `LARGE` 视觉上出现行间过挤，可只对 `compactLineSpacing` 增加一个很小的附加量，例如 `+4 ~ +8`
- 若 `SMALL` 视觉上出现字间过散，可只对 `compactGlyphSpacing` 减少一个很小的附加量，例如 `-2 ~ -4`

这部分建议放在实现阶段通过视觉回归决定，不先写死为首版规则。

## 3. 是否需要新增配置项

建议：需要新增 1 个面向请求的概念配置，后端静态参数尽量复用现有配置项，不新增自由数值入口。

### 3.1 需要新增

- 请求模型新增 `fontSizeLevel`
  - 枚举值：`SMALL / MEDIUM / LARGE`
  - 默认值：`MEDIUM`
  - 这是用户概念，也是前后端交互的唯一字号字段

### 3.2 不建议新增

第一版不建议新增以下自由配置项：

- `standard-font-scale`
- `compact-font-scale`
- `compact-large-glyph-spacing`
- `compact-small-line-spacing`
- 任意数值型字号输入

原因：

- 这些配置会把“字号”重新暴露成工程参数，弱化用户概念
- 会显著扩大测试组合
- 当前已有 `standardPaddingRatio`、`compactTargetGlyphHeight` 等底层参数，足够承接内部映射

### 3.3 推荐的实现边界

建议把配置分为两层：

- 用户层：只认 `fontSizeLevel`
- 内部层：继续使用 `standardPaddingRatio`、`compactTargetGlyphHeight`、`compactPaddingRatio`

这里需要补一条实现边界：

- `fontSizeLevel` 的映射结果必须是“请求级布局参数”或独立的 preset 解析结果
- 不允许在运行时直接修改全局 `CopybookProperties`
- 原因是 `CopybookProperties` 属于全局共享配置，若在请求处理中直接改写，会带来并发污染和跨请求串值风险

如果需要把映射参数做成可配置，建议也使用“预设表”方式，而不是开放单点自由参数。例如：

- `copybook.font-size-presets.standard.small.padding-ratio`
- `copybook.font-size-presets.standard.medium.padding-ratio`
- `copybook.font-size-presets.standard.large.padding-ratio`
- `copybook.font-size-presets.compact.small.target-glyph-height`
- `copybook.font-size-presets.compact.medium.target-glyph-height`
- `copybook.font-size-presets.compact.large.target-glyph-height`

但这是第二优先级。若当前目标是尽快稳定落地，首版可以先把预设值固化在后端映射层，不急着做成外部配置。

## 4. 页面交互建议

## 4.1 交互位置

建议在“字帖样式”和“练习方式”之间，新增“字号”选择区块，保持用户决策顺序如下：

1. 输入文本
2. 选择字帖样式
3. 选择字号
4. 选择练习方式
5. 选择输出格式

这样更符合用户心智：先决定版式，再决定字在版式里的大小。

## 4.2 组件形式

建议复用当前单选卡片样式，不使用滑杆或数值输入框。

推荐文案：

- `SMALL`：更紧凑，适合长文本
- `MEDIUM`：默认推荐，接近当前效果
- `LARGE`：更醒目，适合逐字观察

原因：

- 当前页面已大量使用卡片式单选，复用成本最低
- 三区间离散档位比滑杆更容易理解，也更符合规划书边界

## 4.3 页面反馈

建议补两类轻提示：

- 在字号区块下方显示一句说明
  - `字号影响字形绘制尺寸，不改变纸张大小和导出格式`
- 在结果区“任务信息”中增加一行
  - `字号：SMALL / MEDIUM / LARGE`

## 4.4 与样式联动的提示

建议不在第一版做复杂动态提示，只保留一条稳定说明：

- `STANDARD`：字号变化体现为格内字更满或更收
- `COMPACT`：字号变化会影响单行容纳数量与分页

这条说明可以放在字号区块下，也可以作为 tooltip，但不建议阻塞交互。

## 4.5 默认值与兼容策略

- 默认选中 `MEDIUM`
- 历史无字号请求一律按 `MEDIUM` 解释
- 页面刷新、校验失败、再次生成时保留用户本次字号选择

## 5. 测试与验收清单

## 5.1 参数映射测试

- `MEDIUM` 在 `STANDARD` 下映射为 `standardPaddingRatio = 0.12`
- `MEDIUM` 在 `COMPACT` 下映射为 `compactTargetGlyphHeight = 300`
- `SMALL / LARGE` 能稳定映射到各自参数，不串档、不回退为默认值
- 未显式传字号时，默认按 `MEDIUM` 处理

## 5.2 STANDARD 布局回归

- 不同字号下 `slotWidth / slotHeight` 不变
- 不同字号下每行列数、每页行数不变
- `SMALL / MEDIUM / LARGE` 下字形均不裁切、不贴边、不越出格线
- 中文主字库与 fallback 字形在同一格内的缩放策略一致

## 5.3 COMPACT 布局回归

- 不同字号下 `slotHeight` 语义不变
- 不同字号下 `slotWidth` 能随 `drawWidth` 稳定变化
- `SMALL` 相比 `MEDIUM`，同页通常容纳更多字符或更少分页
- `LARGE` 相比 `MEDIUM`，同页通常容纳更少字符或更多分页
- 混排文本在不同字号下无重叠、无异常换行、无分页死循环

## 5.4 渲染与导出回归

- `TRACE / COPY` 在三档字号下都可正常生成
- 预览 PNG 在三档字号下都能正确展示
- 单页 PNG、多页 ZIP、多页 PDF 在三档字号下都不回退
- 结果区任务信息能正确显示本次字号档位

## 5.5 页面交互测试

- 首页默认选中 `MEDIUM`
- 表单提交后字号选择可回显
- 切换 `STANDARD / COMPACT` 时字号控件状态不丢失
- 表单校验失败时字号控件状态不丢失
- 移动端与桌面端下字号卡片都可正常点击和聚焦

## 5.6 混排与 fallback 回归

- 中文-only 输入在 `MEDIUM` 下结果与 V1.5 基线一致
- 中英数标点混排在三档字号下都能稳定生成
- fallback 字形在 `STANDARD / COMPACT` 下都遵守同一字号映射语义
- 不支持字符仍进入缺字提示，不因新增字号能力改变缺字统计

## 5.7 人工验收结论标准

满足以下条件即可认为字号模型设计通过：

- 用户能以 `SMALL / MEDIUM / LARGE` 理解字号，不需要接触内部参数
- 系统内部仍以“字形绘制尺寸档位”实现，不把字号误建模为传统 `font-size`
- `STANDARD` 体现为格内占比变化，`COMPACT` 体现为目标字高变化
- `MEDIUM` 与当前稳定版本视觉一致
- 三档字号在预览、导出、`TRACE / COPY`、fallback 混排场景下均无明显回退

## 结论

本方案建议把 V1.6 字号能力收敛为一个用户字段 `fontSizeLevel`，对外只暴露 `SMALL / MEDIUM / LARGE`，对内分别映射到：

- `STANDARD`：`standardPaddingRatio`
- `COMPACT`：`compactTargetGlyphHeight`

这样能在不破坏现有 `slot / draw` 语义的前提下，最小成本完成字号能力接入，并把后续实现风险控制在可测试、可回归的范围内。
