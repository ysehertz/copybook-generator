package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import org.springframework.stereotype.Component;

@Component
public class RequestFontSizeLayoutParamsResolver {

    private static final StandardFontSizePreset STANDARD_SMALL_PRESET = new StandardFontSizePreset(154, 0.15d);
    private static final StandardFontSizePreset STANDARD_MEDIUM_PRESET = new StandardFontSizePreset(180, 0.14d);
    private static final StandardFontSizePreset STANDARD_LARGE_PRESET = new StandardFontSizePreset(206, 0.13d);

    private static final CompactFontSizePreset COMPACT_SMALL_PRESET = new CompactFontSizePreset(165, 130, 14, 8, -5, 0.03d);
    private static final CompactFontSizePreset COMPACT_MEDIUM_PRESET = new CompactFontSizePreset(190, 150, 18, 10, -5, 0.035d);
    private static final CompactFontSizePreset COMPACT_LARGE_PRESET = new CompactFontSizePreset(215, 170, 23, 12, -5, 0.04d);

    public RequestFontSizeLayoutParams resolve(CopybookStyle style, FontSizeLevel fontSizeLevel) {
        CopybookStyle resolvedStyle = style == null ? CopybookStyle.STANDARD : style;
        FontSizeLevel resolvedLevel = fontSizeLevel == null ? FontSizeLevel.MEDIUM : fontSizeLevel;
        return new RequestFontSizeLayoutParams(
                resolvedStyle,
                resolvedLevel,
                resolveStandardPreset(resolvedLevel),
                resolveCompactPreset(resolvedLevel)
        );
    }

    private StandardFontSizePreset resolveStandardPreset(FontSizeLevel fontSizeLevel) {
        return switch (fontSizeLevel) {
            case SMALL -> STANDARD_SMALL_PRESET;
            case MEDIUM -> STANDARD_MEDIUM_PRESET;
            case LARGE -> STANDARD_LARGE_PRESET;
        };
    }

    private CompactFontSizePreset resolveCompactPreset(FontSizeLevel fontSizeLevel) {
        return switch (fontSizeLevel) {
            case SMALL -> COMPACT_SMALL_PRESET;
            case MEDIUM -> COMPACT_MEDIUM_PRESET;
            case LARGE -> COMPACT_LARGE_PRESET;
        };
    }
}
