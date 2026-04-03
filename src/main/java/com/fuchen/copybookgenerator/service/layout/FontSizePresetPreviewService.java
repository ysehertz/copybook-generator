package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.CompactFontSizePresetForm;
import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import com.fuchen.copybookgenerator.model.FontSizePresetConfigForm;
import com.fuchen.copybookgenerator.model.FontSizePreviewCard;
import com.fuchen.copybookgenerator.model.FontSizePreviewResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.OutputFormat;
import com.fuchen.copybookgenerator.model.StandardFontSizePresetForm;
import com.fuchen.copybookgenerator.service.dictionary.DictionaryService;
import com.fuchen.copybookgenerator.service.render.RenderService;
import com.fuchen.copybookgenerator.service.storage.TaskStorageService;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class FontSizePresetPreviewService {

    private final CopybookProperties copybookProperties;
    private final DictionaryService dictionaryService;
    private final RenderService renderService;
    private final TaskStorageService taskStorageService;

    public FontSizePresetPreviewService(CopybookProperties copybookProperties,
                                        DictionaryService dictionaryService,
                                        RenderService renderService,
                                        TaskStorageService taskStorageService) {
        this.copybookProperties = copybookProperties;
        this.dictionaryService = dictionaryService;
        this.renderService = renderService;
        this.taskStorageService = taskStorageService;
    }

    public FontSizePreviewResult preview(FontSizePresetConfigForm form) {
        FontSizePreviewResult result = new FontSizePreviewResult();
        String previewText = normalizePreviewText(form.getPreviewText());
        LayoutService layoutService = createPreviewLayoutService(form);

        List<FontSizePreviewCard> standardCards = previewStyle(form, previewText, CopybookStyle.STANDARD, layoutService);
        List<FontSizePreviewCard> compactCards = previewStyle(form, previewText, CopybookStyle.COMPACT, layoutService);

        result.setStandardPreviews(standardCards);
        result.setCompactPreviews(compactCards);
        boolean success = standardCards.stream().allMatch(FontSizePreviewCard::isSuccess)
                && compactCards.stream().allMatch(FontSizePreviewCard::isSuccess);
        result.setSuccess(success);
        result.setMessage(success ? "真实预览已刷新，以下图片来自当前表单值的临时生成结果。"
                : "部分真实预览生成失败，请检查输入后重试。");
        return result;
    }

    private List<FontSizePreviewCard> previewStyle(FontSizePresetConfigForm form,
                                                   String previewText,
                                                   CopybookStyle style,
                                                   LayoutService layoutService) {
        List<FontSizePreviewCard> cards = new ArrayList<>();
        for (FontSizeLevel level : FontSizeLevel.values()) {
            cards.add(previewOne(form, previewText, style, level, layoutService));
        }
        return cards;
    }

    private FontSizePreviewCard previewOne(FontSizePresetConfigForm form,
                                           String previewText,
                                           CopybookStyle style,
                                           FontSizeLevel level,
                                           LayoutService layoutService) {
        FontSizePreviewCard card = new FontSizePreviewCard();
        card.setStyle(style);
        card.setFontSizeLevel(level);

        DictionaryScanResult scanResult = new DictionaryScanResult();
        try {
            GenerateRequest request = new GenerateRequest();
            request.setText(previewText);
            request.setStyle(style);
            request.setFontSizeLevel(level);
            request.setPracticeMode(form.getPreviewPracticeMode());
            request.setOutputFormat(OutputFormat.PNG);

            scanResult = dictionaryService.scan(request);
            LayoutPlan layoutPlan = layoutService.plan(request, scanResult);
            String taskId = taskStorageService.createTaskId();
            var renderResult = renderService.render(request, layoutPlan, taskId);

            card.setSuccess(true);
            card.setMessage("已基于当前未保存参数生成真实预览。");
            card.setPageCount(layoutPlan.getPageCount());
            card.setPreviewUrls(renderResult.getPreviewUrls());
        } catch (RuntimeException ex) {
            card.setSuccess(false);
            card.setMessage("生成失败: " + ex.getMessage());
            card.setPageCount(0);
            card.setPreviewUrls(List.of());
        }

        card.setSkippedCharCount(scanResult.getSkippedCharCount());
        return card;
    }

    private LayoutService createPreviewLayoutService(FontSizePresetConfigForm form) {
        FontSizePresetLookup lookup = new FormFontSizePresetLookup(form);
        RequestFontSizeLayoutParamsResolver resolver =
                new RequestFontSizeLayoutParamsResolver(lookup, DefaultFontSizePresetCatalog.DEFAULT_FONT_SCHEME_KEY);
        return new PlaceholderLayoutService(copybookProperties, resolver);
    }

    private String normalizePreviewText(String previewText) {
        if (previewText == null || previewText.isBlank()) {
            return "春江花月夜春江花月夜";
        }
        return previewText.trim();
    }

    private static final class FormFontSizePresetLookup implements FontSizePresetLookup {

        private final Map<FontSizeLevel, RequestFontSizeLayoutParams> valuesByLevel;

        private FormFontSizePresetLookup(FontSizePresetConfigForm form) {
            Map<FontSizeLevel, StandardFontSizePreset> standardPresets = new EnumMap<>(FontSizeLevel.class);
            Map<FontSizeLevel, CompactFontSizePreset> compactPresets = new EnumMap<>(FontSizeLevel.class);

            for (StandardFontSizePresetForm preset : form.getStandardPresets()) {
                standardPresets.put(preset.getFontSizeLevel(), new StandardFontSizePreset(
                        preset.getCellSize(),
                        preset.getPaddingRatio()
                ));
            }
            for (CompactFontSizePresetForm preset : form.getCompactPresets()) {
                compactPresets.put(preset.getFontSizeLevel(), new CompactFontSizePreset(
                        preset.getGlyphHeight(),
                        preset.getTargetGlyphHeight(),
                        preset.getLineSpacing(),
                        preset.getGlyphSpacing(),
                        preset.getLatinInnerSpacingAdjust(),
                        preset.getVerticalAlignOffsetRatio()
                ));
            }

            this.valuesByLevel = new EnumMap<>(FontSizeLevel.class);
            for (FontSizeLevel level : FontSizeLevel.values()) {
                valuesByLevel.put(level, new RequestFontSizeLayoutParams(
                        CopybookStyle.STANDARD,
                        level,
                        standardPresets.get(level),
                        compactPresets.get(level)
                ));
            }
        }

        @Override
        public RequestFontSizeLayoutParams resolve(String fontSchemeKey, FontSizeLevel fontSizeLevel) {
            return valuesByLevel.get(fontSizeLevel == null ? FontSizeLevel.MEDIUM : fontSizeLevel);
        }

        @Override
        public List<RequestFontSizeLayoutParams> findAll(String fontSchemeKey) {
            return List.copyOf(valuesByLevel.values());
        }
    }
}
