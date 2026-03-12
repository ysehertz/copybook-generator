package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;

public record RequestFontSizeLayoutParams(
        CopybookStyle style,
        FontSizeLevel fontSizeLevel,
        StandardFontSizePreset standardPreset,
        CompactFontSizePreset compactPreset
) {
}
