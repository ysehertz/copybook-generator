# V1.6 COMPACT 英文单词组内间距修复

## 修复背景

`COMPACT` 已支持英文按单词级 token 换行，但此前 token 内部字形仍沿用全局 `glyphSpacing`，导致单词虽然整词换行，视觉上却仍像被大间隔拆开的独立字符。

## 本次边界

- 只修复 `COMPACT` 下英文 `LATIN_WORD` token 的组内间距
- 词内间距模型升级为请求级 preset 参数
- 不修改 tokenizer 规则
- 不修改 `STANDARD`
- 不修改导出链路、fallback 协议和全局配置

## 实现说明

- 布局层保留 `ParsedToken` 边界，不再把 `COMPACT` 片段直接压平成单一 glyph 列表
- token 与 token 之间继续使用原有 `glyphSpacing`
- `LATIN_WORD` token 内部改为使用更紧凑的 spacing
- 超长英文单词进入兜底拆分时，拆分后的子段继续沿用英文词内紧凑间距
- 后续校准中，继续下调了 `LATIN_WORD` 词内 spacing 和横向 padding，进一步压缩单词内部可见空白
- 当前词内间距模型升级为请求级 preset 参数：`latinInnerSpacingAdjust = -5`
- `LATIN_WORD` 词内最终间距按 `glyphSpacing + latinInnerSpacingAdjust` 计算，不再依赖临时比例公式

## 验证

- 新增 `shouldUseTighterSpacingInsideCompactEnglishWordTokens`
- `RequestFontSizeLayoutParamsResolverTest` 已覆盖 `latinInnerSpacingAdjust = -5`
- 执行 `mvn -Dtest=CopybookLayoutWorkflowTest test` 通过
- 执行 `mvn clean "-Dtest=CopybookLayoutWorkflowTest,RequestFontSizeLayoutParamsResolverTest" test` 通过
