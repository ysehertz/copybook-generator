package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class RenderResult {

    private List<String> previewUrls = new ArrayList<>();

    public List<String> getPreviewUrls() {
        return previewUrls;
    }

    public void setPreviewUrls(List<String> previewUrls) {
        this.previewUrls = previewUrls;
    }
}
