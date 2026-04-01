package com.fuchen.copybookgenerator.model;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;

public class FontSizePresetConfigForm {

    @Valid
    private List<StandardFontSizePresetForm> standardPresets = createStandardDefaults();

    @Valid
    private List<CompactFontSizePresetForm> compactPresets = createCompactDefaults();

    public List<StandardFontSizePresetForm> getStandardPresets() {
        return standardPresets;
    }

    public void setStandardPresets(List<StandardFontSizePresetForm> standardPresets) {
        this.standardPresets = standardPresets == null ? createStandardDefaults() : standardPresets;
    }

    public List<CompactFontSizePresetForm> getCompactPresets() {
        return compactPresets;
    }

    public void setCompactPresets(List<CompactFontSizePresetForm> compactPresets) {
        this.compactPresets = compactPresets == null ? createCompactDefaults() : compactPresets;
    }

    private static List<StandardFontSizePresetForm> createStandardDefaults() {
        List<StandardFontSizePresetForm> presets = new ArrayList<>();
        for (FontSizeLevel level : FontSizeLevel.values()) {
            StandardFontSizePresetForm preset = new StandardFontSizePresetForm();
            preset.setFontSizeLevel(level);
            presets.add(preset);
        }
        return presets;
    }

    private static List<CompactFontSizePresetForm> createCompactDefaults() {
        List<CompactFontSizePresetForm> presets = new ArrayList<>();
        for (FontSizeLevel level : FontSizeLevel.values()) {
            CompactFontSizePresetForm preset = new CompactFontSizePresetForm();
            preset.setFontSizeLevel(level);
            presets.add(preset);
        }
        return presets;
    }
}
