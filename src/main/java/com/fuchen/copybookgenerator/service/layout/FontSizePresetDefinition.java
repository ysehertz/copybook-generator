package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;

public record FontSizePresetDefinition(
        CopybookStyle style,
        FontSizeLevel fontSizeLevel,
        Integer cellSize,
        Double paddingRatio,
        Integer glyphHeight,
        Integer targetGlyphHeight,
        Integer lineSpacing,
        Integer glyphSpacing,
        Integer latinInnerSpacingAdjust,
        Double verticalAlignOffsetRatio
) {
}
