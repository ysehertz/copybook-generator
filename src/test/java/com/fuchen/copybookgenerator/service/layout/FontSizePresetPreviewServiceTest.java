package com.fuchen.copybookgenerator.service.layout;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fuchen.copybookgenerator.model.CompactFontSizePresetForm;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import com.fuchen.copybookgenerator.model.FontSizePresetConfigForm;
import com.fuchen.copybookgenerator.model.PracticeMode;
import com.fuchen.copybookgenerator.model.StandardFontSizePresetForm;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FontSizePresetPreviewServiceTest {

    @Autowired
    private FontSizePresetPreviewService fontSizePresetPreviewService;

    @Test
    void shouldGenerateRealPreviewUsingUnsavedFormValues() {
        FontSizePresetConfigForm defaultForm = previewForm();
        FontSizePresetConfigForm changedForm = previewForm();
        changedForm.getStandardPresets().get(0).setCellSize(360);
        changedForm.getCompactPresets().get(1).setGlyphHeight(300);
        changedForm.getCompactPresets().get(1).setTargetGlyphHeight(240);
        changedForm.getCompactPresets().get(1).setLineSpacing(40);

        var defaultResult = fontSizePresetPreviewService.preview(defaultForm);
        var changedResult = fontSizePresetPreviewService.preview(changedForm);

        assertTrue(defaultResult.isSuccess());
        assertTrue(changedResult.isSuccess());

        var defaultStandardSmall = defaultResult.getStandardPreviews().stream()
                .filter(card -> card.getFontSizeLevel() == FontSizeLevel.SMALL)
                .findFirst()
                .orElseThrow();
        var changedStandardSmall = changedResult.getStandardPreviews().stream()
                .filter(card -> card.getFontSizeLevel() == FontSizeLevel.SMALL)
                .findFirst()
                .orElseThrow();
        var defaultCompactMedium = defaultResult.getCompactPreviews().stream()
                .filter(card -> card.getFontSizeLevel() == FontSizeLevel.MEDIUM)
                .findFirst()
                .orElseThrow();
        var changedCompactMedium = changedResult.getCompactPreviews().stream()
                .filter(card -> card.getFontSizeLevel() == FontSizeLevel.MEDIUM)
                .findFirst()
                .orElseThrow();

        assertNotNull(defaultStandardSmall.getPrimaryPreviewUrl());
        assertNotNull(changedStandardSmall.getPrimaryPreviewUrl());
        assertNotNull(defaultCompactMedium.getPrimaryPreviewUrl());
        assertNotNull(changedCompactMedium.getPrimaryPreviewUrl());
        assertFalse(defaultStandardSmall.getPrimaryPreviewUrl().equals(changedStandardSmall.getPrimaryPreviewUrl()));
        assertFalse(defaultCompactMedium.getPrimaryPreviewUrl().equals(changedCompactMedium.getPrimaryPreviewUrl()));
        assertTrue(changedStandardSmall.getPageCount() > defaultStandardSmall.getPageCount());
        assertTrue(changedCompactMedium.getPageCount() > defaultCompactMedium.getPageCount());
    }

    private FontSizePresetConfigForm previewForm() {
        FontSizePresetConfigForm form = new FontSizePresetConfigForm();
        form.setPreviewText("你".repeat(240));
        form.setPreviewPracticeMode(PracticeMode.TRACE);
        form.setStandardPresets(List.of(
                standard(FontSizeLevel.SMALL, 154, 0.15d),
                standard(FontSizeLevel.MEDIUM, 180, 0.14d),
                standard(FontSizeLevel.LARGE, 206, 0.13d)
        ));
        form.setCompactPresets(List.of(
                compact(FontSizeLevel.SMALL, 165, 130, 14, 8, -5, 0.03d),
                compact(FontSizeLevel.MEDIUM, 190, 150, 18, 10, -5, 0.035d),
                compact(FontSizeLevel.LARGE, 215, 170, 23, 12, -5, 0.04d)
        ));
        return form;
    }

    private StandardFontSizePresetForm standard(FontSizeLevel level, int cellSize, double paddingRatio) {
        StandardFontSizePresetForm form = new StandardFontSizePresetForm();
        form.setFontSizeLevel(level);
        form.setCellSize(cellSize);
        form.setPaddingRatio(paddingRatio);
        return form;
    }

    private CompactFontSizePresetForm compact(FontSizeLevel level,
                                              int glyphHeight,
                                              int targetGlyphHeight,
                                              int lineSpacing,
                                              int glyphSpacing,
                                              int latinInnerSpacingAdjust,
                                              double verticalAlignOffsetRatio) {
        CompactFontSizePresetForm form = new CompactFontSizePresetForm();
        form.setFontSizeLevel(level);
        form.setGlyphHeight(glyphHeight);
        form.setTargetGlyphHeight(targetGlyphHeight);
        form.setLineSpacing(lineSpacing);
        form.setGlyphSpacing(glyphSpacing);
        form.setLatinInnerSpacingAdjust(latinInnerSpacingAdjust);
        form.setVerticalAlignOffsetRatio(verticalAlignOffsetRatio);
        return form;
    }
}
