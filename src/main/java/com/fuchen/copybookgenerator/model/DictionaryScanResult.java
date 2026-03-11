package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class DictionaryScanResult {

    private List<String> renderableChars = new ArrayList<>();
    private List<String> missingChars = new ArrayList<>();

    public List<String> getRenderableChars() {
        return renderableChars;
    }

    public void setRenderableChars(List<String> renderableChars) {
        this.renderableChars = renderableChars;
    }

    public List<String> getMissingChars() {
        return missingChars;
    }

    public void setMissingChars(List<String> missingChars) {
        this.missingChars = missingChars;
    }
}
