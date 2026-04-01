package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseFontSizePresetLookup implements FontSizePresetLookup {

    private final FontSizePresetRepository repository;
    private final DefaultFontSizePresetCatalog defaultCatalog;

    public DatabaseFontSizePresetLookup(FontSizePresetRepository repository) {
        this.repository = repository;
        this.defaultCatalog = new DefaultFontSizePresetCatalog();
    }

    @Override
    public RequestFontSizeLayoutParams resolve(String fontSchemeKey, FontSizeLevel fontSizeLevel) {
        FontSizeLevel resolvedLevel = fontSizeLevel == null ? FontSizeLevel.MEDIUM : fontSizeLevel;
        try {
            Map<CopybookStyle, FontSizePresetDefinition> presets = findDefinitions(fontSchemeKey, resolvedLevel);
            FontSizePresetDefinition standard = presets.get(CopybookStyle.STANDARD);
            FontSizePresetDefinition compact = presets.get(CopybookStyle.COMPACT);
            if (!isComplete(standard, compact)) {
                return defaultCatalog.resolve(resolvedLevel);
            }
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
        } catch (DataAccessException ex) {
            return defaultCatalog.resolve(resolvedLevel);
        }
    }

    @Override
    public List<RequestFontSizeLayoutParams> findAll(String fontSchemeKey) {
        return List.of(FontSizeLevel.SMALL, FontSizeLevel.MEDIUM, FontSizeLevel.LARGE).stream()
                .map(level -> resolve(fontSchemeKey, level))
                .toList();
    }

    private Map<CopybookStyle, FontSizePresetDefinition> findDefinitions(String fontSchemeKey, FontSizeLevel fontSizeLevel) {
        Map<CopybookStyle, FontSizePresetDefinition> definitions = new EnumMap<>(CopybookStyle.class);
        for (FontSizePresetDefinition definition : repository.findByFontSchemeKey(fontSchemeKey)) {
            if (definition.fontSizeLevel() == fontSizeLevel) {
                definitions.put(definition.style(), definition);
            }
        }
        return definitions;
    }

    private boolean isComplete(FontSizePresetDefinition standard, FontSizePresetDefinition compact) {
        return standard != null
                && compact != null
                && standard.cellSize() != null
                && standard.paddingRatio() != null
                && compact.glyphHeight() != null
                && compact.targetGlyphHeight() != null
                && compact.lineSpacing() != null
                && compact.glyphSpacing() != null
                && compact.latinInnerSpacingAdjust() != null
                && compact.verticalAlignOffsetRatio() != null;
    }
}
