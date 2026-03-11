package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class GenerateResult {

    private boolean success;
    private String message;
    private String taskId;
    private int pageCount;
    private List<String> previewUrls = new ArrayList<>();
    private String downloadUrl;
    private List<String> missingChars = new ArrayList<>();
    private int skippedCharCount;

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

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public int getPageCount() {
        return pageCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public List<String> getPreviewUrls() {
        return previewUrls;
    }

    public void setPreviewUrls(List<String> previewUrls) {
        this.previewUrls = previewUrls;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public List<String> getMissingChars() {
        return missingChars;
    }

    public void setMissingChars(List<String> missingChars) {
        this.missingChars = missingChars;
    }

    public int getSkippedCharCount() {
        return skippedCharCount;
    }

    public void setSkippedCharCount(int skippedCharCount) {
        this.skippedCharCount = skippedCharCount;
    }
}
