# V1.6 字号模型二次校准方案

## 定位

本次调整是对 `V1.6` 字号能力的二次校准，目标是重新标定“正常大小”的视觉基线。

这次调整不是重做布局体系，也不是修改 `slot / draw` 架构。需要保持以下前提不变：

- 页面尺寸不变
- 页边距不变
- 导出协议不变
- `STANDARD` 仍只调 `draw` 占比
- `COMPACT` 仍只调目标字高
- 不在运行时直接修改全局 `CopybookProperties`

核心判断：

- 当前第一版字号实现整体仍偏大
- 原因不是页面框架过小，而是字库原始素材视觉尺寸偏大，导致当前绘制映射的视觉基线偏高
- 产品新判断提出“以当前 `SMALL` 档为参照，再明显缩小一截，回到正常区间”的方向
- 这里的“约 `50%`”是视觉校准信号，不应被机械转换为内部参数减半

因此，本次本质上是“字号基线重标定”，不是“布局架构调整”。

## 1. 校准原则

## 1.1 外部语义不变

对用户仍只暴露三档：

- `SMALL`
- `MEDIUM`
- `LARGE`

不新增第四档，不改页面交互形式，不改表单控件类型。

## 1.2 内部语义不变

对系统内部，字号仍表示“字形绘制尺寸档位”，不是传统排版里的 `font-size`。

推荐流程仍应保持为：

1. 页面提交 `fontSizeLevel`
2. 后端将 `fontSizeLevel + style` 解析为请求级布局参数
3. 布局层按现有 `slot / draw` 规则计算最终 `drawWidth / drawHeight`

## 1.3 默认档位策略

新的默认档位仍建议命名为 `MEDIUM`。

原因：

- 用户心智不需要重学，`SMALL / MEDIUM / LARGE` 仍是稳定三档
- 这次变更的本质是“基线重标定”，不是“档位语义重命名”
- 默认值仍应放在中间档，便于未来继续微调上下边界

但需要明确：

- 新的 `MEDIUM` 不再等于第一版实现里的 `MEDIUM`
- 新的 `MEDIUM` 应代表“二次校准后新的正常大小”

## 2. 新的参数区间建议

## 2.1 设计思路

本次重标定以“当前第一版 `SMALL`”为旧基准：

- `STANDARD` 旧基准：`standardPaddingRatio = 0.18`，近似 `draw` 占 `slot` 比例约 `64%`
- `COMPACT` 旧基准：`compactTargetGlyphHeight = 270`

新的产品判断并不是要求内部参数“严格减半”，而是要求视觉结果“明显变小，并回到正常区间”。

因此这次应采用保守二次校准，而不是激进压缩：

- 新 `MEDIUM` 必须明显小于已实现版本
- 新三档整体都要下压
- 但不能把字压到影响中文主字库、fallback、`TRACE / COPY` 可读性和练习性的程度

这里的“约 `50%`”只作为方向参考，不作为参数直接换算公式。

## 2.2 STANDARD 新参数建议

`STANDARD` 保持 `slot` 不变，只通过 `standardPaddingRatio` 重标定 `draw` 占比。

| 档位 | 建议参数 | 对应 draw 占 slot 的近似比例 | 相对已实现版本的方向 | 说明 |
| --- | --- | --- | --- | --- |
| `SMALL` | `standardPaddingRatio = 0.24` | `52%` | 明显更小 | 偏小档，适合长文本，但仍保留练习可读性 |
| `MEDIUM` | `standardPaddingRatio = 0.21` | `58%` | 明显更小 | 新默认档，作为第二轮人工体验的正常大小候选 |
| `LARGE` | `standardPaddingRatio = 0.18` | `64%` | 小于已实现中大档 | 仍比新默认更醒目，但不回到第一版整体偏大的区间 |

说明：

- 近似比例按 `1 - 2 * paddingRatio` 理解
- 由于实际 `drawWidth / drawHeight` 仍受字形原始宽高比影响，最终像素结果会有轻微波动
- 这组三档是保守下压，不再追求接近第一版实现的视觉饱满度，但也避免把字压到过小

设计意图：

- 让新的 `MEDIUM` 成为“明显小于已实现版本，并回到正常区间”的默认档
- 让新的 `LARGE` 仍保持“更大”的用户语义，但不回到第一版偏大的视觉区间
- 让新的 `SMALL` 成为真正可用的小字档，而不是因过度校正损伤练习性

## 2.3 COMPACT 新参数建议

`COMPACT` 保持 `compactGlyphHeight = 350`、`compactPaddingRatio = 0.04` 不变，只重标定 `compactTargetGlyphHeight`。

| 档位 | 建议参数 | 相对已实现版本的方向 | 说明 |
| --- | --- | --- | --- |
| `SMALL` | `compactTargetGlyphHeight = 210` | 明显更小 | 偏小档，提升单页容量，但仍保留足够字形辨识度 |
| `MEDIUM` | `compactTargetGlyphHeight = 230` | 明显更小 | 新默认档，作为第二轮人工体验的正常大小候选 |
| `LARGE` | `compactTargetGlyphHeight = 250` | 中度下压 | 比新默认更醒目，但仍低于已实现版本 |

说明：

- 当前有效 `maxDrawHeight` 仍为 `322`
- 本次建议值低于上限，因此不会触发静默截断
- 第一版不联动 `compactGlyphSpacing`、`compactLineSpacing`

设计意图：

- 直接把 `COMPACT` 的视觉基线压低到更正常的阅读与练习区间
- 保持三档差异清晰，但不让任何一档因为过度缩小而损伤可读性

## 2.4 为什么这次采用保守二次校准

本次建议采用保守二次校准，而不是激进校准，原因如下：

- 人工反馈指出的是“整体仍偏大”，并没有指出“小字不够小”是核心问题
- 当前系统同时承载中文主字库、fallback、`TRACE / COPY`、预览和导出，多链路都依赖同一套缩放语义
- 若参数压得过猛，最先受影响的往往不是分页，而是字形辨识度、描红可见性和练习舒适度
- 第二轮人工体验的目标应是先回到“正常区间”，而不是一次性把字号压到边界附近

为什么这组新参数更适合作为第二轮人工体验候选：

- 它们相对已实现版本有明确下压，能回应“整体偏大”的真实反馈
- 又没有机械把视觉反馈翻译成内部参数减半，避免过度校正
- `STANDARD` 下仍能保证中文字形在格内有足够存在感
- `COMPACT` 下仍能保证连续书写、fallback 混排和 `COPY` 模式可用
- 如果第二轮体验后仍需继续缩小，还保留了安全的继续微调空间

## 3. 默认档位建议

建议默认档位仍为 `MEDIUM`，且保留这个命名。

明确结论：

- 默认值：仍为 `MEDIUM`
- 命名：仍为 `MEDIUM`
- 语义：从“第一版中档”切换为“二次校准后的正常大小基线”

兼容解释：

- 用户看到的仍是三档中间项作为默认，符合直觉
- 代码层面不需要引入 `NORMAL`、`DEFAULT` 等新枚举
- 文档和验收中必须强调：`MEDIUM` 的像素结果已经重标定，不能再按旧实现理解

## 4. STANDARD / COMPACT 新映射规则

## 4.1 STANDARD 映射规则

`STANDARD` 继续采用：

- 固定 `slotWidth / slotHeight = standardCellSize`
- 按字号档位映射 `standardPaddingRatio`
- 使用现有等比缩放规则计算 `drawWidth / drawHeight`

新映射表：

- `SMALL -> standardPaddingRatio = 0.24`
- `MEDIUM -> standardPaddingRatio = 0.21`
- `LARGE -> standardPaddingRatio = 0.18`

实现边界：

- 这只是 `draw` 占比重标定
- 不能改 `standardCellSize`
- 不能改分页规则
- 不能引入新的 `STANDARD` 专用布局分支

## 4.2 COMPACT 映射规则

`COMPACT` 继续采用：

- 固定 `slotHeight = compactGlyphHeight`
- 按字号档位映射 `compactTargetGlyphHeight`
- 使用现有等比缩放规则计算 `drawWidth`
- 使用现有 `slotWidth = drawWidth + padding` 逻辑参与换行和分页

新映射表：

- `SMALL -> compactTargetGlyphHeight = 210`
- `MEDIUM -> compactTargetGlyphHeight = 230`
- `LARGE -> compactTargetGlyphHeight = 250`

实现边界：

- 不能改 `compactGlyphHeight`
- 不能改 `compactPaddingRatio`
- 第一版不联动 `compactGlyphSpacing`
- 第一版不联动 `compactLineSpacing`

## 4.3 为什么这次不联动 spacing

结论：当前没有足够理由证明必须联动 spacing，因此本次不联动。

理由：

- 用户反馈的核心问题是“字本身偏大”，不是“字距和行距失衡”
- `COMPACT` 的行内容量已经会随着 `drawWidth` 变小而自然增加，不需要额外修改 `glyphSpacing`
- 如果在同一轮里同时改 `targetGlyphHeight + spacing`，很难定位视觉变化究竟来自哪里
- 本次目标是先完成“基线重标定”，最小化变量最稳妥

需要接受的结果：

- 新字号整体缩小后，`COMPACT` 的行间视觉留白会比第一版更明显
- 这属于本轮可接受结果，只要不破坏版式稳定性，就不构成必须联动 spacing 的证据

## 5. 实现边界

## 5.1 请求级参数，不改全局配置

`fontSizeLevel` 的映射结果必须是“请求级布局参数”或独立的 preset 解析结果。

明确禁止：

- 在请求处理中直接修改全局 `CopybookProperties`
- 根据某个请求动态覆写 `standardPaddingRatio`
- 根据某个请求动态覆写 `compactTargetGlyphHeight`

原因：

- `CopybookProperties` 是全局共享配置
- 若在运行时直接修改，会造成并发污染
- 不同请求之间会出现字号串值风险

正确实现边界：

- 全局配置只作为静态基线
- 每次请求根据 `style + fontSizeLevel` 解析出一份独立布局参数
- 后续布局与渲染只消费该请求级参数对象或 preset 结果

## 5.2 本次变更的本质

必须在实现和评审中明确：

- 本次是字号基线重标定
- 不是改 `slot / draw` 语义
- 不是改页面框架
- 不是改字库素材本身
- 不是重新定义 `TRACE / COPY`

## 6. 对 fallback、TRACE/COPY、分页、导出的影响点

## 6.1 对 fallback 的影响

影响结论：

- `fallback` 不需要新增专用字号逻辑
- `fallback` 仍复用现有主链路中的同一套字号映射语义

具体影响：

- `STANDARD` 下，fallback 字形会和主字库字形一样，按新的 `draw` 占比缩小
- `COMPACT` 下，fallback 字形会和主字库字形一样，按新的目标字高缩小
- 因为本次整体字号下压，fallback 的视觉跳大问题有机会被缓解

需要重点观察：

- 英文、数字、标点在极小档下是否过细、过空
- 标点类 fallback 字形在 `STANDARD` 小档下是否显得过分稀疏

## 6.2 对 TRACE / COPY 的影响

影响结论：

- `TRACE / COPY` 的语义不变
- 透明度规则不变
- 但由于字整体更小，视觉感受会发生变化

具体影响：

- `TRACE` 下小字可能更依赖清晰边缘，需关注缩小时是否仍可辨认
- `COPY` 下小字的浅色显示更容易显弱，需重点看最小档是否仍有足够可见性

## 6.3 对分页的影响

`STANDARD`：

- 分页规则理论上不变
- 每行列数、每页行数不变
- 变化只体现在格内字更小

`COMPACT`：

- 目标字高变小后，`drawWidth` 与 `slotWidth` 也会随之减小
- 同页可容纳字符数会明显增加
- 分页页数通常会减少

这属于预期变化，不是回归缺陷。

## 6.4 对导出的影响

导出协议不变：

- 单页 `PNG`
- 多页 `ZIP`
- 多页 `PDF`

变化只在页面内容视觉密度，不在文件协议或下载链路。

## 7. 自动化测试需要调整的项

## 7.1 参数映射断言更新

原有与第一版字号值绑定的断言需要全部改为新标定值。

新的核心断言：

- `STANDARD`
  - `SMALL -> 0.24`
  - `MEDIUM -> 0.21`
  - `LARGE -> 0.18`
- `COMPACT`
  - `SMALL -> 210`
  - `MEDIUM -> 230`
  - `LARGE -> 250`

## 7.2 默认值断言更新

需要保留：

- 默认档位仍为 `MEDIUM`

需要更新：

- 默认 `MEDIUM` 的像素结果不再等于第一版实现
- 所有“`MEDIUM` 接近旧视觉基线”的测试预期都要下调

## 7.3 STANDARD 相关测试调整

需要继续验证：

- `slot` 不变
- 每行列数不变
- 每页行数不变
- `draw` 不越界

需要新增或改严：

- 新三档下 `drawWidth / drawHeight` 明显整体小于第一版实现
- 新 `MEDIUM` 必须明显小于旧 `SMALL`
- fallback 字形在新 `SMALL`、新 `MEDIUM` 下仍不裁切

## 7.4 COMPACT 相关测试调整

需要继续验证：

- `compactGlyphHeight` 不变
- `compactPaddingRatio` 不变
- `compactGlyphSpacing` 不变
- `compactLineSpacing` 不变

需要新增或改严：

  - 新 `MEDIUM = 230` 不触发任何截断
- 新三档下 `slotWidth` 随缩小方向稳定减小
- 长文本在新 `SMALL / MEDIUM / LARGE` 下分页数应呈可解释变化

建议的趋势断言：

- 同一文本下，`SMALL` 页数应小于等于 `MEDIUM`
- 同一文本下，`MEDIUM` 页数应小于等于 `LARGE`
- 同一文本下，`SMALL` 单行平均容纳字符数应大于等于 `MEDIUM`

## 7.5 TRACE / COPY 与导出测试调整

需要继续验证：

- 三档字号都能生成预览图
- 三档字号都能完成单页 `PNG`、多页 `ZIP`、多页 `PDF`
- `TRACE / COPY` 在三档字号下都仍有明显深浅差异

需要新增重点：

- 新 `SMALL` 和新 `MEDIUM` 下，`COPY` 模式的字形不能弱到近似不可见

## 7.6 并发与请求隔离测试

由于本次继续强调“请求级布局参数”，建议补一组隔离测试：

- 并发请求 `SMALL / MEDIUM / LARGE` 混跑时，结果不能互相串值
- 同进程内连续请求不同字号时，后一个请求不能继承前一个请求的字号映射结果

## 8. 人工验收重点

## 8.1 新默认档是否像“正常大小”

首要验收点：

- 新 `MEDIUM` 是否终于达到产品认可的“正常大小”
- 其视觉尺寸应明显小于第一版 `SMALL`
- 不应再出现“默认档普遍显大”的主观感受

## 8.2 三档差异是否清晰但不过激

需要同时满足：

- `SMALL / MEDIUM / LARGE` 肉眼可区分
- 三档仍处于同一产品区间，不出现某一档完全不可用

重点看：

- `STANDARD` 下 `SMALL` 是否小到影响临摹
- `COMPACT` 下 `SMALL` 是否小到影响连续书写辨识
- `LARGE` 是否仍比 `MEDIUM` 更醒目，但不回到第一版偏大的问题

## 8.3 fallback 小字是否仍可用

重点看混排文本：

- 英文
- 数字
- 常见标点

关注点：

- 小字号下是否过细
- 标点是否过度缩小
- 中英数混排时视觉重心是否还能接受

## 8.4 TRACE / COPY 可用性

重点关注：

- `TRACE` 下小字是否仍足够清楚
- `COPY` 下小字是否仍看得见
- 最小档是否还能支持实际练习，而不是只剩理论可生成

## 8.5 COMPACT 的分页收益是否符合预期

重点关注：

- 新字号整体缩小后，`COMPACT` 是否确实能容纳更多内容
- 页数下降是否符合“更紧凑”的用户感知
- 虽然行间看起来会更松，但整体版式是否仍稳定

## 9. 结论

本次二次校准建议如下：

- 默认档位仍为 `MEDIUM`
- 但新的 `MEDIUM` 代表重标定后的正常大小，不再沿用第一版实现的视觉基线
- `STANDARD` 通过更大的 `paddingRatio` 整体下压 `draw` 占比
- `COMPACT` 通过更小的 `compactTargetGlyphHeight` 整体下压目标字高
- 不改 `slot / draw` 架构，不改页面尺寸，不改页边距，不改导出协议
- 不联动 spacing，不运行时修改全局 `CopybookProperties`

建议采用的新映射为：

- `STANDARD`
  - `SMALL -> 0.24`
  - `MEDIUM -> 0.21`
  - `LARGE -> 0.18`
- `COMPACT`
  - `SMALL -> 210`
  - `MEDIUM -> 230`
  - `LARGE -> 250`

这组参数的目标不是保留第一版字号观感，而是主动把视觉基线压到新的产品判断区间内，作为 V1.6 后续实现与验收的直接依据。
