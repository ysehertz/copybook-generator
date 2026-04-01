package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.CompactFontSizePresetForm;
import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import com.fuchen.copybookgenerator.model.FontSizePresetConfigForm;
import com.fuchen.copybookgenerator.model.StandardFontSizePresetForm;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FontSizePresetAdminService {

    private final FontSizePresetRepository repository;
    private final DefaultFontSizePresetCatalog defaultCatalog;
    private final String defaultFontSchemeKey;

    public FontSizePresetAdminService(FontSizePresetRepository repository,
                                      CopybookProperties copybookProperties) {
        this.repository = repository;
        this.defaultCatalog = new DefaultFontSizePresetCatalog();
        this.defaultFontSchemeKey = copybookProperties.getDefaultFontSchemeKey();
    }

    public FontSizePresetConfigForm loadForm() {
        Map<CopybookStyle, Map<FontSizeLevel, FontSizePresetDefinition>> definitions = definitionsByStyleAndLevel();
        FontSizePresetConfigForm form = new FontSizePresetConfigForm();
        form.setStandardPresets(FontSizeLevel.values().length == 0 ? List.of() : buildStandardForms(definitions));
        form.setCompactPresets(FontSizeLevel.values().length == 0 ? List.of() : buildCompactForms(definitions));
        return form;
    }

    @Transactional
    public void save(FontSizePresetConfigForm form) {
        repository.ensureFontScheme(defaultFontSchemeKey, "Default");
        long fontSchemeId = repository.findFontSchemeId(defaultFontSchemeKey)
                .orElseThrow(() -> new IllegalStateException("default font scheme is missing"));

        for (StandardFontSizePresetForm preset : form.getStandardPresets()) {
            repository.upsertPreset(fontSchemeId, new FontSizePresetDefinition(
                    CopybookStyle.STANDARD,
                    preset.getFontSizeLevel(),
                    preset.getCellSize(),
                    preset.getPaddingRatio(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            ));
        }

        for (CompactFontSizePresetForm preset : form.getCompactPresets()) {
            repository.upsertPreset(fontSchemeId, new FontSizePresetDefinition(
                    CopybookStyle.COMPACT,
                    preset.getFontSizeLevel(),
                    null,
                    null,
                    preset.getGlyphHeight(),
                    preset.getTargetGlyphHeight(),
                    preset.getLineSpacing(),
                    preset.getGlyphSpacing(),
                    preset.getLatinInnerSpacingAdjust(),
                    preset.getVerticalAlignOffsetRatio()
            ));
        }
    }

    private List<StandardFontSizePresetForm> buildStandardForms(
            Map<CopybookStyle, Map<FontSizeLevel, FontSizePresetDefinition>> definitions) {
        return List.of(FontSizeLevel.SMALL, FontSizeLevel.MEDIUM, FontSizeLevel.LARGE).stream()
                .map(level -> toStandardForm(definitions.get(CopybookStyle.STANDARD).get(level)))
                .toList();
    }

    private List<CompactFontSizePresetForm> buildCompactForms(
            Map<CopybookStyle, Map<FontSizeLevel, FontSizePresetDefinition>> definitions) {
        return List.of(FontSizeLevel.SMALL, FontSizeLevel.MEDIUM, FontSizeLevel.LARGE).stream()
                .map(level -> toCompactForm(definitions.get(CopybookStyle.COMPACT).get(level)))
                .toList();
    }

    private Map<CopybookStyle, Map<FontSizeLevel, FontSizePresetDefinition>> definitionsByStyleAndLevel() {
        Map<CopybookStyle, Map<FontSizeLevel, FontSizePresetDefinition>> definitions = new EnumMap<>(CopybookStyle.class);
        definitions.put(CopybookStyle.STANDARD, new EnumMap<>(FontSizeLevel.class));
        definitions.put(CopybookStyle.COMPACT, new EnumMap<>(FontSizeLevel.class));

        for (FontSizePresetDefinition definition : defaultCatalog.listDefaults()) {
            definitions.get(definition.style()).put(definition.fontSizeLevel(), definition);
        }
        for (FontSizePresetDefinition definition : repository.findByFontSchemeKey(defaultFontSchemeKey)) {
            definitions.get(definition.style()).put(definition.fontSizeLevel(), definition);
        }
        return definitions;
    }

    private StandardFontSizePresetForm toStandardForm(FontSizePresetDefinition definition) {
        StandardFontSizePresetForm form = new StandardFontSizePresetForm();
        form.setFontSizeLevel(definition.fontSizeLevel());
        form.setCellSize(definition.cellSize());
        form.setPaddingRatio(definition.paddingRatio());
        return form;
    }

    private CompactFontSizePresetForm toCompactForm(FontSizePresetDefinition definition) {
        CompactFontSizePresetForm form = new CompactFontSizePresetForm();
        form.setFontSizeLevel(definition.fontSizeLevel());
        form.setGlyphHeight(definition.glyphHeight());
        form.setTargetGlyphHeight(definition.targetGlyphHeight());
        form.setLineSpacing(definition.lineSpacing());
        form.setGlyphSpacing(definition.glyphSpacing());
        form.setLatinInnerSpacingAdjust(definition.latinInnerSpacingAdjust());
        form.setVerticalAlignOffsetRatio(definition.verticalAlignOffsetRatio());
        return form;
    }
}
