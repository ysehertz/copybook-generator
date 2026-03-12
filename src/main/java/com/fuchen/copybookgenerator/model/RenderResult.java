package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;
import java.nio.file.Path;

public class RenderResult {

    private String taskId;
    private List<String> previewUrls = new ArrayList<>();
    private List<Path> previewPaths = new ArrayList<>();

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public List<String> getPreviewUrls() {
        return previewUrls;
    }

    public void setPreviewUrls(List<String> previewUrls) {
        this.previewUrls = previewUrls;
    }

    public List<Path> getPreviewPaths() {
        return previewPaths;
    }

    public void setPreviewPaths(List<Path> previewPaths) {
        this.previewPaths = previewPaths;
    }
}
