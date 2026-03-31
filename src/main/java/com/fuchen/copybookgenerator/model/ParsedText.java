package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class ParsedText {

    private CopybookStyle style;
    private List<ParsedLine> lines = new ArrayList<>();

    public CopybookStyle getStyle() {
        return style;
    }

    public void setStyle(CopybookStyle style) {
        this.style = style;
    }

    public List<ParsedLine> getLines() {
        return lines;
    }

    public void setLines(List<ParsedLine> lines) {
        this.lines = lines;
    }
}
