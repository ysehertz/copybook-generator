package com.fuchen.copybookgenerator.model;

public class PlacedGlyph {

    private String character;
    private String imagePath;
    // Legacy draw bounds kept for render pipeline compatibility.
    private int x;
    private int y;
    private int width;
    private int height;
    private int slotX;
    private int slotY;
    private int slotWidth;
    private int slotHeight;
    private int drawX;
    private int drawY;
    private int drawWidth;
    private int drawHeight;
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

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
        this.drawX = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
        this.drawY = y;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
        this.drawWidth = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
        this.drawHeight = height;
    }

    public int getSlotX() {
        return slotX;
    }

    public void setSlotX(int slotX) {
        this.slotX = slotX;
    }

    public int getSlotY() {
        return slotY;
    }

    public void setSlotY(int slotY) {
        this.slotY = slotY;
    }

    public int getSlotWidth() {
        return slotWidth;
    }

    public void setSlotWidth(int slotWidth) {
        this.slotWidth = slotWidth;
    }

    public int getSlotHeight() {
        return slotHeight;
    }

    public void setSlotHeight(int slotHeight) {
        this.slotHeight = slotHeight;
    }

    public int getDrawX() {
        return drawX;
    }

    public void setDrawX(int drawX) {
        this.drawX = drawX;
        this.x = drawX;
    }

    public int getDrawY() {
        return drawY;
    }

    public void setDrawY(int drawY) {
        this.drawY = drawY;
        this.y = drawY;
    }

    public int getDrawWidth() {
        return drawWidth;
    }

    public void setDrawWidth(int drawWidth) {
        this.drawWidth = drawWidth;
        this.width = drawWidth;
    }

    public int getDrawHeight() {
        return drawHeight;
    }

    public void setDrawHeight(int drawHeight) {
        this.drawHeight = drawHeight;
        this.height = drawHeight;
    }

    public boolean hasSlotBounds() {
        return slotWidth > 0 && slotHeight > 0;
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
