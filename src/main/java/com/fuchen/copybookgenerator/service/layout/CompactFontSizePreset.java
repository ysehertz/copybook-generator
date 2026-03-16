package com.fuchen.copybookgenerator.service.layout;

public record CompactFontSizePreset(
        int glyphHeight,
        int targetGlyphHeight,
        int lineSpacing,
        int glyphSpacing,
        int latinInnerSpacingAdjust,
        double verticalAlignOffsetRatio
) {
}
