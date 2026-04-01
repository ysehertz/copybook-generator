package com.fuchen.copybookgenerator.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;

public class CompactFontSizePresetForm {

    @NotNull(message = "缺少字号档位")
    private FontSizeLevel fontSizeLevel;

    @NotNull(message = "请输入 glyphHeight")
    @Range(min = 80, max = 400, message = "glyphHeight 需在 80 到 400 之间")
    private Integer glyphHeight;

    @NotNull(message = "请输入 targetGlyphHeight")
    @Range(min = 60, max = 320, message = "targetGlyphHeight 需在 60 到 320 之间")
    private Integer targetGlyphHeight;

    @NotNull(message = "请输入 lineSpacing")
    @Range(min = 0, max = 80, message = "lineSpacing 需在 0 到 80 之间")
    private Integer lineSpacing;

    @NotNull(message = "请输入 glyphSpacing")
    @Range(min = 0, max = 40, message = "glyphSpacing 需在 0 到 40 之间")
    private Integer glyphSpacing;

    @NotNull(message = "请输入 latinInnerSpacingAdjust")
    @Range(min = -20, max = 20, message = "latinInnerSpacingAdjust 需在 -20 到 20 之间")
    private Integer latinInnerSpacingAdjust;

    @NotNull(message = "请输入 verticalAlignOffsetRatio")
    @DecimalMin(value = "0.00", message = "verticalAlignOffsetRatio 不能小于 0")
    @DecimalMax(value = "0.20", message = "verticalAlignOffsetRatio 不能大于 0.20")
    private Double verticalAlignOffsetRatio;

    public FontSizeLevel getFontSizeLevel() {
        return fontSizeLevel;
    }

    public void setFontSizeLevel(FontSizeLevel fontSizeLevel) {
        this.fontSizeLevel = fontSizeLevel;
    }

    public Integer getGlyphHeight() {
        return glyphHeight;
    }

    public void setGlyphHeight(Integer glyphHeight) {
        this.glyphHeight = glyphHeight;
    }

    public Integer getTargetGlyphHeight() {
        return targetGlyphHeight;
    }

    public void setTargetGlyphHeight(Integer targetGlyphHeight) {
        this.targetGlyphHeight = targetGlyphHeight;
    }

    public Integer getLineSpacing() {
        return lineSpacing;
    }

    public void setLineSpacing(Integer lineSpacing) {
        this.lineSpacing = lineSpacing;
    }

    public Integer getGlyphSpacing() {
        return glyphSpacing;
    }

    public void setGlyphSpacing(Integer glyphSpacing) {
        this.glyphSpacing = glyphSpacing;
    }

    public Integer getLatinInnerSpacingAdjust() {
        return latinInnerSpacingAdjust;
    }

    public void setLatinInnerSpacingAdjust(Integer latinInnerSpacingAdjust) {
        this.latinInnerSpacingAdjust = latinInnerSpacingAdjust;
    }

    public Double getVerticalAlignOffsetRatio() {
        return verticalAlignOffsetRatio;
    }

    public void setVerticalAlignOffsetRatio(Double verticalAlignOffsetRatio) {
        this.verticalAlignOffsetRatio = verticalAlignOffsetRatio;
    }
}
