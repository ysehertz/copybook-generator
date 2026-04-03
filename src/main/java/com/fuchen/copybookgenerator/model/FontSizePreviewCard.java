package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class FontSizePreviewCard {

    private CopybookStyle style;
    private FontSizeLevel fontSizeLevel;
    private boolean success;
    private String message;
    private int pageCount;
    private int skippedCharCount;
    private List<String> previewUrls = new ArrayList<>();

    public CopybookStyle getStyle() {
        return style;
    }

    public void setStyle(CopybookStyle style) {
        this.style = style;
    }

    public FontSizeLevel getFontSizeLevel() {
        return fontSizeLevel;
    }

    public void setFontSizeLevel(FontSizeLevel fontSizeLevel) {
        this.fontSizeLevel = fontSizeLevel;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getPageCount() {
        return pageCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public int getSkippedCharCount() {
        return skippedCharCount;
    }

    public void setSkippedCharCount(int skippedCharCount) {
        this.skippedCharCount = skippedCharCount;
    }

    public List<String> getPreviewUrls() {
        return previewUrls;
    }

    public void setPreviewUrls(List<String> previewUrls) {
        this.previewUrls = previewUrls == null ? new ArrayList<>() : previewUrls;
    }

    public String getPrimaryPreviewUrl() {
        return previewUrls == null || previewUrls.isEmpty() ? null : previewUrls.get(0);
    }
}
