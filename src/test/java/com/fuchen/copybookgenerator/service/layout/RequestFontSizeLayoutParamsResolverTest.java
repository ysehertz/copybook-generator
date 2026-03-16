package com.fuchen.copybookgenerator.service.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class RequestFontSizeLayoutParamsResolverTest {

    private final RequestFontSizeLayoutParamsResolver resolver = new RequestFontSizeLayoutParamsResolver();

    @Test
    void shouldDefaultToMediumWhenFontSizeLevelMissing() {
        RequestFontSizeLayoutParams params = resolver.resolve(CopybookStyle.STANDARD, null);

        assertEquals(FontSizeLevel.MEDIUM, params.fontSizeLevel());
        assertEquals(180, params.standardPreset().cellSize());
        assertEquals(0.14d, params.standardPreset().paddingRatio());
        assertEquals(190, params.compactPreset().glyphHeight());
        assertEquals(150, params.compactPreset().targetGlyphHeight());
        assertEquals(18, params.compactPreset().lineSpacing());
        assertEquals(10, params.compactPreset().glyphSpacing());
        assertEquals(-5, params.compactPreset().latinInnerSpacingAdjust());
        assertEquals(0.035d, params.compactPreset().verticalAlignOffsetRatio());
    }

    @Test
    void shouldMapStandardAndCompactPresetsForEachFontSizeLevel() {
        RequestFontSizeLayoutParams small = resolver.resolve(CopybookStyle.STANDARD, FontSizeLevel.SMALL);
        RequestFontSizeLayoutParams medium = resolver.resolve(CopybookStyle.STANDARD, FontSizeLevel.MEDIUM);
        RequestFontSizeLayoutParams large = resolver.resolve(CopybookStyle.STANDARD, FontSizeLevel.LARGE);

        assertEquals(154, small.standardPreset().cellSize());
        assertEquals(0.15d, small.standardPreset().paddingRatio());
        assertEquals(165, small.compactPreset().glyphHeight());
        assertEquals(130, small.compactPreset().targetGlyphHeight());
        assertEquals(14, small.compactPreset().lineSpacing());
        assertEquals(8, small.compactPreset().glyphSpacing());
        assertEquals(-5, small.compactPreset().latinInnerSpacingAdjust());
        assertEquals(0.03d, small.compactPreset().verticalAlignOffsetRatio());

        assertEquals(180, medium.standardPreset().cellSize());
        assertEquals(0.14d, medium.standardPreset().paddingRatio());
        assertEquals(190, medium.compactPreset().glyphHeight());
        assertEquals(150, medium.compactPreset().targetGlyphHeight());
        assertEquals(18, medium.compactPreset().lineSpacing());
        assertEquals(10, medium.compactPreset().glyphSpacing());
        assertEquals(-5, medium.compactPreset().latinInnerSpacingAdjust());
        assertEquals(0.035d, medium.compactPreset().verticalAlignOffsetRatio());

        assertEquals(206, large.standardPreset().cellSize());
        assertEquals(0.13d, large.standardPreset().paddingRatio());
        assertEquals(215, large.compactPreset().glyphHeight());
        assertEquals(170, large.compactPreset().targetGlyphHeight());
        assertEquals(23, large.compactPreset().lineSpacing());
        assertEquals(12, large.compactPreset().glyphSpacing());
        assertEquals(-5, large.compactPreset().latinInnerSpacingAdjust());
        assertEquals(0.04d, large.compactPreset().verticalAlignOffsetRatio());
    }

    @Test
    void shouldKeepRequestLevelPresetsIsolatedAcrossMixedCalls() throws Exception {
        var executor = Executors.newFixedThreadPool(3);
        try {
            Future<RequestFontSizeLayoutParams> small = executor.submit(resolve(CopybookStyle.STANDARD, FontSizeLevel.SMALL));
            Future<RequestFontSizeLayoutParams> medium = executor.submit(resolve(CopybookStyle.COMPACT, FontSizeLevel.MEDIUM));
            Future<RequestFontSizeLayoutParams> large = executor.submit(resolve(CopybookStyle.STANDARD, FontSizeLevel.LARGE));

            RequestFontSizeLayoutParams smallParams = small.get();
            RequestFontSizeLayoutParams mediumParams = medium.get();
            RequestFontSizeLayoutParams largeParams = large.get();

            assertEquals(154, smallParams.standardPreset().cellSize());
            assertEquals(190, mediumParams.compactPreset().glyphHeight());
            assertEquals(206, largeParams.standardPreset().cellSize());
            assertNotEquals(smallParams.standardPreset().cellSize(), largeParams.standardPreset().cellSize());
            assertNotEquals(smallParams.compactPreset().glyphSpacing(), mediumParams.compactPreset().glyphSpacing());
            assertNotEquals(smallParams.compactPreset().verticalAlignOffsetRatio(), mediumParams.compactPreset().verticalAlignOffsetRatio());
        } finally {
            executor.shutdownNow();
        }
    }

    private Callable<RequestFontSizeLayoutParams> resolve(CopybookStyle style, FontSizeLevel level) {
        return () -> resolver.resolve(style, level);
    }
}
