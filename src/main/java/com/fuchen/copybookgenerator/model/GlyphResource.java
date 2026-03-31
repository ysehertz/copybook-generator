package com.fuchen.copybookgenerator.model;

public class GlyphResource {

    private String character;
    private String imagePath;
    private int width;
    private int height;
    private CopybookStyle style;
    private GlyphSourceType sourceType = GlyphSourceType.DICTIONARY;

    public String getCharacter() {
        return character;
    }

    public void setCharacter(String character) {
        this.character = character;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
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

    public CopybookStyle getStyle() {
        return style;
    }

    public void setStyle(CopybookStyle style) {
        this.style = style;
    }

    public GlyphSourceType getSourceType() {
        return sourceType;
    }

    public void setSourceType(GlyphSourceType sourceType) {
        this.sourceType = sourceType;
    }
}
