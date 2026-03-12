# V1.6 字号模型第三轮修订方案

## 定位

第三轮修订的目标，不再只是把字形本身缩小，而是把“字号”重新定义为一组会联动版式骨架的请求级布局预设。

最新人工反馈已经说明两点：

- 当前字仍然偏大，整体还需要继续缩小，目标可接近当前的一半量级
- 只缩 `draw` 已经不够，因为版式骨架没有同步缩小，导致
  - `STANDARD` 的田字格仍显过大
  - `COMPACT` 的横线格行间距仍显过大

因此本次修订必须把字号从“仅影响绘制尺寸”升级为“影响骨架 + 绘制”的请求级布局模型，但仍保持现有 `slot / draw` 双层语义。

本次明确不做：

- 不改页面尺寸
- 不改页边距
- 不改导出协议
- 不推翻 `slot / draw` 架构
- 不在运行时修改全局 `CopybookProperties`

## 1. 核心结论

## 1.1 对用户的定义

对外仍只暴露三档：

- `SMALL`
- `MEDIUM`
- `LARGE`

不新增第四档，不改交互形式。

## 1.2 对系统内部的定义

`fontSizeLevel` 不再只映射单一参数，而是映射为一组“请求级布局参数 preset”。

建议理解为：

- `STANDARD`：字号 = `slot` 尺寸 + `draw` 占比的联动预设
- `COMPACT`：字号 = 目标字高 + 行距 + 必要字距的联动预设

实现边界保持不变：

- 全局 `CopybookProperties` 只作为静态基线
- 每次请求根据 `style + fontSizeLevel` 解析出独立 preset
- 布局与渲染只消费该请求级参数，不改写全局配置

## 2. 第三轮的设计原则

## 2.1 继续缩小，但不只缩字形

前两轮的主要问题在于，字号缩小后，版式骨架没有同步收敛，视觉上会出现：

- 字小了，但格子仍大，页面显空
- 字小了，但行距仍大，横线格显松

所以第三轮应同时处理：

- 字形变小
- 骨架同步收紧

## 2.2 仍保留 slot/draw 双层语义

这次不是把 `slot` 和 `draw` 合并，而是让二者一起参与字号映射：

- `slot` 继续表达版式占位
- `draw` 继续表达字形在占位中的实际绘制尺寸

区别只在于：

- 以前 `STANDARD` 近似“固定 slot，只调 draw”
- 现在 `STANDARD` 改为“slot 与 draw 同步联动”
- 以前 `COMPACT` 近似“固定行高，只调目标字高”
- 现在 `COMPACT` 改为“目标字高、行距、必要字距同步联动”

## 2.3 默认档仍建议为 MEDIUM

建议默认档位仍为 `MEDIUM`。

原因：

- 用户心智稳定
- 三档结构不变
- 中档仍应承担“正常大小”的默认职责

但需要明确：

- 新 `MEDIUM` 已不等于前两轮任一版本的 `MEDIUM`
- 它应代表第三轮联动版式骨架后的新正常基线

## 3. 第三轮参数区间建议

## 3.1 基线说明

当前静态基线来自现有配置：

- `standardCellSize = 350`
- `standardPaddingRatio = 0.12`
- `compactGlyphHeight = 350`
- `compactLineSpacing = 40`
- `compactGlyphSpacing = 20`
- `compactTargetGlyphHeight = 300`

第三轮建议把这些值视为“默认骨架基线”，然后按字号档位做请求级缩放。

## 3.2 STANDARD 新参数建议

`STANDARD` 需要同时缩小：

- `standardCellSize`
- `standardPaddingRatio`

这里的思路不是继续把 `paddingRatio` 越抬越高，而是让格子本身缩小，同时维持一个相对稳定、可练习的格内占比。

建议参数表：

| 档位 | `standardCellSize` | `standardPaddingRatio` | 近似 draw 占 slot 比例 | 说明 |
| --- | --- | --- | --- | --- |
| `SMALL` | `180` | `0.14` | `72%` | 最紧凑，格子和字都明显缩小，适合高密度练习 |
| `MEDIUM` | `210` | `0.13` | `74%` | 新默认档，作为正常大小候选 |
| `LARGE` | `240` | `0.12` | `76%` | 保持三档中最大，但仍显著小于当前已实现版本 |

设计理由：

- 格子尺寸直接下压，比单纯提高 padding 更符合“田字格大小也要同步缩小”的反馈
- `paddingRatio` 只做小幅微调，避免格内字形被过度压扁
- 这样可以让格线、字形、页面密度同步进入更正常的区间

视觉预期：

- 新 `MEDIUM` 会明显小于当前实现
- 新 `LARGE` 也会比当前实现更紧凑
- 新 `SMALL` 会进一步提升单页容量，但仍保留格内临摹可读性

## 3.3 COMPACT 新参数建议

`COMPACT` 需要同时联动：

- `compactTargetGlyphHeight`
- `compactLineSpacing`
- `compactGlyphSpacing`

其中：

- `compactTargetGlyphHeight` 是主效应
- `compactLineSpacing` 是骨架同步收紧的必要参数
- `compactGlyphSpacing` 只做小幅联动，避免字缩小后字间显得过散

建议参数表：

| 档位 | `compactTargetGlyphHeight` | `compactLineSpacing` | `compactGlyphSpacing` | 说明 |
| --- | --- | --- | --- | --- |
| `SMALL` | `150` | `18` | `10` | 最紧凑，适合长文本和更高页面利用率 |
| `MEDIUM` | `175` | `24` | `12` | 新默认档，作为正常大小候选 |
| `LARGE` | `200` | `30` | `14` | 三档中最大，但仍明显小于当前实现 |

补充说明：

- `compactGlyphHeight` 作为 slot 高度骨架，也建议与字号联动，否则行框会继续显大
- 建议对应取值：
  - `SMALL -> 190`
  - `MEDIUM -> 220`
  - `LARGE -> 250`

原因：

- 如果只调 `targetGlyphHeight + lineSpacing` 而不调 `compactGlyphHeight`，横线格本体仍会显得过高
- 反馈里提到的是“横线格行间距没有同步缩小”，本质上不仅是行间距，还是整行骨架偏大
- 因此 `COMPACT` 的第三轮应把“行框高度 + 目标字高 + 行距 + 小幅字距”作为同一套联动 preset

## 3.4 为什么 glyph spacing 只做小幅联动

`COMPACT` 的 `glyphSpacing` 这次可以纳入，但必须控制幅度。

理由：

- 字缩小后，如果字距不动，视觉上会显散
- 但字距不是这轮反馈的主问题，不能让它成为主变量
- 所以建议只做保守联动，例如从 `20` 下压到 `10 / 12 / 14`

这能解决“字小了但横向太散”的问题，同时不至于引入新的重叠风险。

## 4. 新的映射模型

## 4.1 STANDARD 映射模型

`STANDARD` 建议改为：

1. 根据 `fontSizeLevel` 解析请求级 `standardCellSize`
2. 根据 `fontSizeLevel` 解析请求级 `standardPaddingRatio`
3. 用请求级 `cellSize` 计算每行列数、每页行数、slot 位置
4. 再用请求级 `paddingRatio` 计算 `drawWidth / drawHeight`

这意味着第三轮后，`STANDARD` 的字号将同时影响：

- 格子大小
- 字在格内的占比
- 每行列数
- 每页行数
- 分页结果

但 `slot / draw` 语义仍然成立：

- `slot` 仍是田字格占位
- `draw` 仍是格内字形绘制

## 4.2 COMPACT 映射模型

`COMPACT` 建议改为：

1. 根据 `fontSizeLevel` 解析请求级 `compactGlyphHeight`
2. 根据 `fontSizeLevel` 解析请求级 `compactTargetGlyphHeight`
3. 根据 `fontSizeLevel` 解析请求级 `compactLineSpacing`
4. 根据 `fontSizeLevel` 解析请求级 `compactGlyphSpacing`
5. 用请求级行骨架重新计算行高、换行和分页

这意味着第三轮后，`COMPACT` 的字号将同时影响：

- 行框高度
- 字形目标高度
- 行间节奏
- 字间节奏
- 每页行数
- 每行容纳数量
- 分页结果

但仍不扩展到：

- 页面尺寸
- 页边距
- 导出协议

## 4.3 请求级 preset 结构建议

建议把字号映射结果显式建模为请求级 preset，而不是零散参数。

例如概念上分为：

- `StandardFontSizePreset`
  - `cellSize`
  - `paddingRatio`
- `CompactFontSizePreset`
  - `glyphHeight`
  - `targetGlyphHeight`
  - `lineSpacing`
  - `glyphSpacing`

这可以避免：

- 到处散落 `if (fontSizeLevel == ...)`
- 在布局计算中混用全局值和请求值
- 实现时误改全局 `CopybookProperties`

## 5. 默认档位建议

建议默认档位仍为 `MEDIUM`。

第三轮建议含义：

- `SMALL`：高密度、更紧凑
- `MEDIUM`：正常大小，新默认
- `LARGE`：更舒展，但也小于当前实现

这与用户直觉一致，也便于人工体验比较。

## 6. 对现有测试口径的影响

第三轮后，很多现有测试口径不能只“改数值”，而必须重写假设。

## 6.1 必须重写的 STANDARD 测试口径

以下旧口径需要废弃：

- 不同字号下 `slotWidth / slotHeight` 不变
- 不同字号下每行列数不变
- 不同字号下每页行数不变

第三轮新口径应改为：

- 不同字号下 `slotWidth / slotHeight` 随 preset 正确变化
- `SMALL` 的列数应大于等于 `MEDIUM`
- `MEDIUM` 的列数应大于等于 `LARGE`
- `SMALL` 的页内容量应大于等于 `MEDIUM`
- `MEDIUM` 的页内容量应大于等于 `LARGE`
- 任一档位下 `draw` 都不能越出 `slot`

## 6.2 必须重写的 COMPACT 测试口径

以下旧口径需要废弃：

- 不同字号下 `slotHeight` 语义不变
- `compactGlyphHeight` 不变
- `compactGlyphSpacing` 不变
- `compactLineSpacing` 不变

第三轮新口径应改为：

- `compactGlyphHeight` 随字号档位正确变化
- `compactLineSpacing` 随字号档位正确变化
- `compactGlyphSpacing` 随字号档位正确变化
- `SMALL` 页数应小于等于 `MEDIUM`
- `MEDIUM` 页数应小于等于 `LARGE`
- `SMALL` 单行平均容纳字符数应大于等于 `MEDIUM`
- 任一档位下不得出现重叠、异常换行或分页失稳

## 6.3 需要保留但要改断言值的测试

这些测试逻辑仍保留，但断言值必须更新：

- 默认档位仍为 `MEDIUM`
- 结果区能正确显示字号档位
- `TRACE / COPY` 在三档字号下都能生成
- 单页 `PNG`、多页 `ZIP`、多页 `PDF` 都能导出
- 并发请求间字号参数不串值

## 6.4 fallback 相关测试口径

需要保留并加强：

- fallback 字形与中文主字库共用同一套请求级字号 preset
- `STANDARD` 下 fallback 在不同 `cellSize` 下不裁切
- `COMPACT` 下 fallback 在不同 `glyphHeight / targetHeight` 下换行稳定
- 标点、数字、英文字母在 `SMALL` 档下仍可辨认

## 7. 风险与验证重点

## 7.1 主要风险

- `STANDARD` 缩小格子后，列数和页数都会变化，测试面扩大
- `COMPACT` 同时联动四个参数后，换行和分页更敏感
- 小字号下 `COPY` 模式的浅色字形可见性可能继续下降
- fallback 标点在最小档下可能显得过细

## 7.2 人工验收重点

第三轮人工体验必须重点看：

- 新 `MEDIUM` 是否终于回到正常大小
- `STANDARD` 的田字格是否不再显得过大过空
- `COMPACT` 的行间是否不再显得过松
- `SMALL / MEDIUM / LARGE` 三档差异是否清晰
- `TRACE / COPY` 下小字号是否仍可练习
- 中英数标点混排下，fallback 是否仍可读

## 8. 结论

第三轮建议将字号模型正式升级为“请求级骨架联动 preset”：

- `STANDARD`
  - 联动 `cellSize + paddingRatio`
- `COMPACT`
  - 联动 `glyphHeight + targetGlyphHeight + lineSpacing + glyphSpacing`

建议采用的新参数区间为：

- `STANDARD`
  - `SMALL -> cellSize 180, paddingRatio 0.14`
  - `MEDIUM -> cellSize 210, paddingRatio 0.13`
  - `LARGE -> cellSize 240, paddingRatio 0.12`
- `COMPACT`
  - `SMALL -> glyphHeight 190, targetGlyphHeight 150, lineSpacing 18, glyphSpacing 10`
  - `MEDIUM -> glyphHeight 220, targetGlyphHeight 175, lineSpacing 24, glyphSpacing 12`
  - `LARGE -> glyphHeight 250, targetGlyphHeight 200, lineSpacing 30, glyphSpacing 14`

默认档位仍建议为 `MEDIUM`。

这份方案的核心不是推翻现有架构，而是在保留 `slot / draw`、请求级参数解析、fallback / `TRACE / COPY` / 导出链路的前提下，把字号能力升级为真正能影响版式骨架的第三轮模型。
