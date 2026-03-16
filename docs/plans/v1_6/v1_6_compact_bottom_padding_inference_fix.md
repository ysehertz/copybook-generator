# V1.6 COMPACT 下边距推导修复

## 变更背景

- 现有 `COMPACT` 垂直定位是在固定行框高度内，先按居中值计算，再用 `verticalAlignOffsetRatio` 推导上边距。
- 小字号下，这会让字形更容易显得偏上，不符合中文阅读与练写的视觉习惯。

## 本轮修复

- 保留 `glyphHeight` 和 `targetGlyphHeight` 的固定高度体系。
- 取消“上边距推导”定位。
- 改为仅使用现有 `verticalAlignOffsetRatio` 推导“下边距目标值”。
- 顶部留白不再单独推导，而是由固定行框高度自然反推。
- 渲染层横线位置不调整，继续沿用现有实现。

## 受影响文件

- `src/main/java/com/fuchen/copybookgenerator/service/layout/PlaceholderLayoutService.java`
- `src/test/java/com/fuchen/copybookgenerator/service/CopybookLayoutWorkflowTest.java`
- `README.md`
- `docs/v1_6_acceptance_checklist.md`

## 测试说明

- 已调整 `COMPACT` 垂直对齐相关回归测试。
- 已覆盖三档字号与 fallback 字形在新定位公式下不越界。
