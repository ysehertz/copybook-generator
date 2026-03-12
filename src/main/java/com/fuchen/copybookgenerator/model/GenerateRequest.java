package com.fuchen.copybookgenerator.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class GenerateRequest {

    @NotBlank(message = "请输入要生成的文本")
    private String text;

    @NotNull(message = "请选择字帖样式")
    private CopybookStyle style = CopybookStyle.STANDARD;

    @NotNull(message = "请选择输出格式")
    private OutputFormat outputFormat = OutputFormat.PNG;

    @NotNull(message = "请选择练习方式")
    private PracticeMode practiceMode = PracticeMode.TRACE;

    private FontSizeLevel fontSizeLevel = FontSizeLevel.MEDIUM;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public CopybookStyle getStyle() {
        return style;
    }

    public void setStyle(CopybookStyle style) {
        this.style = style;
    }

    public OutputFormat getOutputFormat() {
        return outputFormat;
    }

    public void setOutputFormat(OutputFormat outputFormat) {
        this.outputFormat = outputFormat;
    }

    public PracticeMode getPracticeMode() {
        return practiceMode;
    }

    public void setPracticeMode(PracticeMode practiceMode) {
        this.practiceMode = practiceMode;
    }

    public FontSizeLevel getFontSizeLevel() {
        return fontSizeLevel == null ? FontSizeLevel.MEDIUM : fontSizeLevel;
    }

    public void setFontSizeLevel(FontSizeLevel fontSizeLevel) {
        this.fontSizeLevel = fontSizeLevel;
    }
}
