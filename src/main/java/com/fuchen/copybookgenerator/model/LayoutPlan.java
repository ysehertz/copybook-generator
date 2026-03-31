package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class LayoutPlan {

    private int pageCount;
    private int pageWidth;
    private int pageHeight;
    private int contentX;
    private int contentY;
    private int contentWidth;
    private int contentHeight;
    private CopybookStyle style;
    private List<LayoutPage> pages = new ArrayList<>();

    public int getPageCount() {
        return pageCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public int getPageWidth() {
        return pageWidth;
    }

    public void setPageWidth(int pageWidth) {
        this.pageWidth = pageWidth;
    }

    public int getPageHeight() {
        return pageHeight;
    }

    public void setPageHeight(int pageHeight) {
        this.pageHeight = pageHeight;
    }

    public int getContentX() {
        return contentX;
    }

    public void setContentX(int contentX) {
        this.contentX = contentX;
    }

    public int getContentY() {
        return contentY;
    }

    public void setContentY(int contentY) {
        this.contentY = contentY;
    }

    public int getContentWidth() {
        return contentWidth;
    }

    public void setContentWidth(int contentWidth) {
        this.contentWidth = contentWidth;
    }

    public int getContentHeight() {
        return contentHeight;
    }

    public void setContentHeight(int contentHeight) {
        this.contentHeight = contentHeight;
    }

    public CopybookStyle getStyle() {
        return style;
    }

    public void setStyle(CopybookStyle style) {
        this.style = style;
    }

    public List<LayoutPage> getPages() {
        return pages;
    }

    public void setPages(List<LayoutPage> pages) {
        this.pages = pages;
    }
}
