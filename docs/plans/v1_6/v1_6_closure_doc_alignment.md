# V1.6 收口文档对齐记录

## 背景

V1.6 实际运行配置已经默认切换到 `layout_engine_chars_visual_center`，且该字库素材统一高度为 `350`。但 README 与验收清单中仍残留部分 `layout_engine_chars` / `300` 的旧口径，影响收口判断。

## 本次收口范围

- 对齐 README 中的默认主字库说明
- 对齐 `docs/v1_6_acceptance_checklist.md` 的验收口径
- 不修改 Java 实现、接口契约、依赖树和运行配置

## 收口结论

- V1.6 默认主字库口径统一为 `layout_engine_chars_visual_center`
- V1.6 默认主字库素材高度统一口径为 `350`
- `layout_engine_chars` 保留为 V1.5 历史兼容素材说明，不再作为 V1.6 默认口径

## 交叉核验结果

- `src/main/resources/application.yml` 当前 `copybook.layout-engine-dir=layout_engine_chars_visual_center`
- `resource/` 下同时存在 `layout_engine_chars_visual_center` 与 `layout_engine_chars`
- `mvn test` 已通过，当前测试总数 `63`，无失败、无错误
