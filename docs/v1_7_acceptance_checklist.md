# V1.7 验收清单

## 版本目标

`V1.7` 的核心目标是将当前写死在代码中的字号参数迁移到数据库，并提供独立的参数配置页面，用于调整现有 `SMALL / MEDIUM / LARGE` 三档参数。

本版本同时要求在数据模型和服务层为后续“多字体方案”扩展预留边界，但不在本轮交付字体切换 UI。

## 功能验收项

- `STANDARD / COMPACT` 的三档字号参数不再写死在代码常量中，而是由数据库驱动。
- 系统启动后存在一套可用的默认字号参数数据，默认口径与当前 `V1.6` 基线一致。
- 生成主链路在接收 `SMALL / MEDIUM / LARGE` 请求时，会从数据库读取对应参数并参与布局。
- 页面新增独立的字号参数配置页，用于编辑现有三档参数。
- 配置页与现有生成页分离，不把参数编辑逻辑混入主生成页面。
- 配置页支持分别调整 `STANDARD` 与 `COMPACT` 两套参数。
- `STANDARD` 下可调整至少 `cellSize`、`paddingRatio`。
- `COMPACT` 下可调整至少 `glyphHeight`、`targetGlyphHeight`、`lineSpacing`、`glyphSpacing`、`latinInnerSpacingAdjust`、`verticalAlignOffsetRatio`。
- 调整并保存后，新的三档参数会持久化到数据库，并在后续生成请求中生效。
- 参数保存后不会破坏当前 `SMALL / MEDIUM / LARGE` 三档语义，也不会新增独立 `CUSTOM` 档位。
- 数据模型已包含“字体方案”维度，可支持未来新增其他字体方案。
- 当前版本即使只启用一个默认字体方案，相关查询和存储边界也不与单一字体目录强耦合。

## 已覆盖自动化测试项

- 数据库初始化后会生成默认字号参数，且默认值与 `V1.6` 基线一致。
- `STANDARD / COMPACT` 在三档字号下都能从数据库正确读取参数。
- 数据库读取失败、数据缺失或档位缺失时，系统行为可控，不出现无意义空指针或脏数据透传。
- 参数保存接口对数值边界、必填项和非法输入具备校验。
- 保存后的参数会被生成链路读取，且不同档位不会串值污染。
- 配置页控制器与模板已覆盖默认值展示、提交回显和校验失败回显。
- `STANDARD / COMPACT`、`TRACE / COPY`、预览、PNG、PDF、ZIP 在数据库驱动参数下保持稳定。
- 与当前默认字体方案关联的参数查询稳定，且为未来多字体扩展保留查询入口。

## 需手工确认项

- 配置页中的三档参数调整流程是否清晰，不会与生成页职责混淆。
- 调整 `STANDARD` 三档参数后，格子尺寸、格内字形占比和分页观感是否符合预期。
- 调整 `COMPACT` 三档参数后，行框高度、字距、行距、分页和垂直位置是否符合预期。
- 保存新参数后，返回生成页再次生成时，三档效果是否与配置结果一致。
- 当前默认字体方案下参数修改是否稳定生效，不会误影响其他未来预留方案。
- 移动端下新增配置页是否至少基础可用。

## 本次验收结果

验收时间：`2026-04-01`

- 已通过自动化回归，覆盖默认 seed、数据库读取、失败兜底、配置页默认值与回显、保存后再次生成生效，以及 `STANDARD / COMPACT`、`TRACE / COPY`、预览、PNG、PDF、ZIP 主链路。
- 已确认字号参数编辑入口独立于生成页，配置职责未混入首页主生成流程。
- 已确认当前默认字体方案仍以 `default` 作为查询边界，参数存取按 `fontSchemeKey` 组织，未与单一素材目录写死耦合。
- 已确认配置页包含 `viewport`、自适应 grid 与移动端断点样式，当前口径可认为“移动端基础可用”，但仍不以移动端精细交互优化为本轮目标。

## 自动化验证映射

- 默认 seed 与 `V1.6` 基线一致：`DatabaseFontSizePresetLookupTest.shouldBootstrapDefaultSchemeAndSixDefaultPresets`、`DatabaseFontSizePresetLookupTest.shouldResolveDefaultPresetsFromDatabase`。
- 主链路按数据库读取 `STANDARD / COMPACT` 三档参数：`DatabaseFontSizePresetLookupTest.shouldResolveDefaultPresetsFromDatabase`、`FontSizePresetPageControllerTest.shouldPersistUpdatedPresetsAndAffectLayoutChain`。
- 数据缺失与读取失败兜底：`DatabaseFontSizePresetLookupTest.shouldFallBackToDefaultsWhenPresetRowsAreMissing`、`CopybookGenerationServiceFailureTest.shouldReturnFailureStateWhenRenderFails`。
- 配置页默认展示、提交回显与校验失败回显：`FontSizePresetPageControllerTest.shouldRenderBootstrappedDefaults`、`FontSizePresetPageControllerTest.shouldRejectOutOfRangeValuesWithoutPersisting`、`FontSizePresetPageTemplateRenderingTest.shouldRenderFontSizeConfigPage`、`FontSizePresetPageTemplateRenderingTest.shouldRenderValidationFeedbackOnInvalidSubmit`。
- 保存后再次生成生效且不同档位不串值：`FontSizePresetPageControllerTest.shouldPersistUpdatedPresetsAndAffectLayoutChain`、`RequestFontSizeLayoutParamsResolverTest.shouldKeepRequestLevelPresetsIsolatedAcrossMixedCalls`。
- `STANDARD / COMPACT`、`TRACE / COPY`、预览、PNG、PDF、ZIP 稳定：`CopybookLayoutWorkflowTest.shouldGenerateRealStandardPreviewAndPngDownload`、`CopybookLayoutWorkflowTest.shouldGenerateRealCompactPreview`、`CopybookLayoutWorkflowTest.shouldRenderTraceAndCopyDifferentlyForStandard`、`CopybookLayoutWorkflowTest.shouldRenderTraceAndCopyDifferentlyForCompact`、`CopybookLayoutWorkflowTest.shouldGenerateMultiplePreviewImagesAndZipForMultiPagePng`、`CopybookLayoutWorkflowTest.shouldExportPdfWithCorrectPageCount`。

## 手工确认口径

- 配置页流程清晰：配置入口独立为 `/font-size-config`，控制器与模板未把参数编辑逻辑混入首页生成控制器。
- `STANDARD` 与 `COMPACT` 的参数项齐备：分别覆盖 `cellSize`、`paddingRatio` 以及 `glyphHeight`、`targetGlyphHeight`、`lineSpacing`、`glyphSpacing`、`latinInnerSpacingAdjust`、`verticalAlignOffsetRatio`。
- 保存后返回生成链路再次生效：已由自动化链路确认；手工验收时应重点观察三档切换后的格子尺寸、行框高度、字距、行距与分页观感是否符合预期。
- 默认字体方案边界明确：当前只启用 `default`，修改不会误写到未来预留方案；若后续新增字体方案，仍需单独补充切换与展示验收。
- 移动端基础可用：当前页面采用单列堆叠、自适应字段栅格和触控尺寸输入框，满足本轮基础录入与保存要求。

## 当前已知限制

- 本版本只提供独立配置页，不提供字体切换 UI。
- 本版本只维护现有 `SMALL / MEDIUM / LARGE` 三档，不新增 `CUSTOM` 档位。
- 当前默认只启用一个字体方案，未来多字体能力只做数据模型与服务边界预留。
- 若后续引入更多字体方案，仍需单独补充方案切换、展示与权限边界。

## 暂不纳入范围

- 不改动 `STANDARD / COMPACT` 的基础布局骨架算法。
- 不推翻 `V1.6` 已稳定的 fallback、预览、PNG、PDF、ZIP 主链路。
- 不在本轮交付字体切换 UI。
- 不把参数配置页扩展成完整后台系统。
- 不引入新的字号档位或自由 `CUSTOM` 档位。

## 结论口径

满足以下条件即可认为 `V1.7` 收口完成：

- 三档字号参数已完成数据库化，且默认值与 `V1.6` 稳定基线对齐。
- 独立配置页可完成 `STANDARD / COMPACT` 三档参数查看、修改和保存。
- 生成链路已切换为读取数据库参数，且 `STANDARD / COMPACT`、`TRACE / COPY`、预览、PNG、PDF、ZIP 无明显回退。
- 数据结构和服务边界已为未来多字体扩展留好接口，但未把本轮目标扩散到字体切换 UI。
