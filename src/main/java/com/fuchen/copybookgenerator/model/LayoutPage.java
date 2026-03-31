package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class LayoutPage {

    private int pageNumber;
    private List<LayoutLine> lines = new ArrayList<>();

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public List<LayoutLine> getLines() {
        return lines;
    }

    public void setLines(List<LayoutLine> lines) {
        this.lines = lines;
    }
}
