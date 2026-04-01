package com.fuchen.copybookgenerator.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;

public class StandardFontSizePresetForm {

    @NotNull(message = "缺少字号档位")
    private FontSizeLevel fontSizeLevel;

    @NotNull(message = "请输入 cellSize")
    @Range(min = 80, max = 400, message = "cellSize 需在 80 到 400 之间")
    private Integer cellSize;

    @NotNull(message = "请输入 paddingRatio")
    @DecimalMin(value = "0.00", message = "paddingRatio 不能小于 0")
    @DecimalMax(value = "0.40", message = "paddingRatio 不能大于 0.40")
    private Double paddingRatio;

    public FontSizeLevel getFontSizeLevel() {
        return fontSizeLevel;
    }

    public void setFontSizeLevel(FontSizeLevel fontSizeLevel) {
        this.fontSizeLevel = fontSizeLevel;
    }

    public Integer getCellSize() {
        return cellSize;
    }

    public void setCellSize(Integer cellSize) {
        this.cellSize = cellSize;
    }

    public Double getPaddingRatio() {
        return paddingRatio;
    }

    public void setPaddingRatio(Double paddingRatio) {
        this.paddingRatio = paddingRatio;
    }
}
