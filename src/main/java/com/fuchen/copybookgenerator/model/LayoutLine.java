package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class LayoutLine {

    private int lineIndex;
    private int pageNumber;
    private int x;
    private int y;
    private int width;
    private int height;
    private boolean manualBreakTerminated;
    private List<PlacedGlyph> placedGlyphs = new ArrayList<>();

    public int getLineIndex() {
        return lineIndex;
    }

    public void setLineIndex(int lineIndex) {
        this.lineIndex = lineIndex;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public boolean isManualBreakTerminated() {
        return manualBreakTerminated;
    }

    public void setManualBreakTerminated(boolean manualBreakTerminated) {
        this.manualBreakTerminated = manualBreakTerminated;
    }

    public List<PlacedGlyph> getPlacedGlyphs() {
        return placedGlyphs;
    }

    public void setPlacedGlyphs(List<PlacedGlyph> placedGlyphs) {
        this.placedGlyphs = placedGlyphs;
    }
}
