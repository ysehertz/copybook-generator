package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class FontSizePreviewResult {

    private boolean success;
    private String message;
    private List<FontSizePreviewCard> standardPreviews = new ArrayList<>();
    private List<FontSizePreviewCard> compactPreviews = new ArrayList<>();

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

    public List<FontSizePreviewCard> getStandardPreviews() {
        return standardPreviews;
    }

    public void setStandardPreviews(List<FontSizePreviewCard> standardPreviews) {
        this.standardPreviews = standardPreviews == null ? new ArrayList<>() : standardPreviews;
    }

    public List<FontSizePreviewCard> getCompactPreviews() {
        return compactPreviews;
    }

    public void setCompactPreviews(List<FontSizePreviewCard> compactPreviews) {
        this.compactPreviews = compactPreviews == null ? new ArrayList<>() : compactPreviews;
    }

    public boolean hasPreviewCards() {
        return !standardPreviews.isEmpty() || !compactPreviews.isEmpty();
    }
}
