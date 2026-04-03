package com.fuchen.copybookgenerator.model;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;

public class FontSizePresetConfigForm {

    private String previewText = "春江花月夜春江花月夜";

    private PracticeMode previewPracticeMode = PracticeMode.TRACE;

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

    public String getPreviewText() {
        return previewText;
    }

    public void setPreviewText(String previewText) {
        this.previewText = previewText;
    }

    public PracticeMode getPreviewPracticeMode() {
        return previewPracticeMode == null ? PracticeMode.TRACE : previewPracticeMode;
    }

    public void setPreviewPracticeMode(PracticeMode previewPracticeMode) {
        this.previewPracticeMode = previewPracticeMode;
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
