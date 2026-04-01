package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class DefaultFontSizePresetCatalog {

    public static final String DEFAULT_FONT_SCHEME_KEY = "default";

    private static final List<FontSizePresetDefinition> DEFAULT_PRESETS = List.of(
            new FontSizePresetDefinition(CopybookStyle.STANDARD, FontSizeLevel.SMALL, 154, 0.15d, null, null, null, null, null, null),
            new FontSizePresetDefinition(CopybookStyle.STANDARD, FontSizeLevel.MEDIUM, 180, 0.14d, null, null, null, null, null, null),
            new FontSizePresetDefinition(CopybookStyle.STANDARD, FontSizeLevel.LARGE, 206, 0.13d, null, null, null, null, null, null),
            new FontSizePresetDefinition(CopybookStyle.COMPACT, FontSizeLevel.SMALL, null, null, 165, 130, 14, 8, -5, 0.03d),
            new FontSizePresetDefinition(CopybookStyle.COMPACT, FontSizeLevel.MEDIUM, null, null, 190, 150, 18, 10, -5, 0.035d),
            new FontSizePresetDefinition(CopybookStyle.COMPACT, FontSizeLevel.LARGE, null, null, 215, 170, 23, 12, -5, 0.04d)
    );

    public List<FontSizePresetDefinition> listDefaults() {
        return DEFAULT_PRESETS;
    }

    public RequestFontSizeLayoutParams resolve(FontSizeLevel fontSizeLevel) {
        FontSizeLevel resolvedLevel = fontSizeLevel == null ? FontSizeLevel.MEDIUM : fontSizeLevel;
        Map<CopybookStyle, FontSizePresetDefinition> presets = DEFAULT_PRESETS.stream()
                .filter(definition -> definition.fontSizeLevel() == resolvedLevel)
                .collect(Collectors.toMap(FontSizePresetDefinition::style, definition -> definition));
        FontSizePresetDefinition standard = presets.get(CopybookStyle.STANDARD);
        FontSizePresetDefinition compact = presets.get(CopybookStyle.COMPACT);
        return new RequestFontSizeLayoutParams(
                CopybookStyle.STANDARD,
                resolvedLevel,
                new StandardFontSizePreset(standard.cellSize(), standard.paddingRatio()),
                new CompactFontSizePreset(
                        compact.glyphHeight(),
                        compact.targetGlyphHeight(),
                        compact.lineSpacing(),
                        compact.glyphSpacing(),
                        compact.latinInnerSpacingAdjust(),
                        compact.verticalAlignOffsetRatio()
                )
        );
    }

    public List<RequestFontSizeLayoutParams> listAll() {
        return List.of(FontSizeLevel.SMALL, FontSizeLevel.MEDIUM, FontSizeLevel.LARGE).stream()
                .map(this::resolve)
                .sorted(Comparator.comparing(RequestFontSizeLayoutParams::fontSizeLevel))
                .toList();
    }
}
