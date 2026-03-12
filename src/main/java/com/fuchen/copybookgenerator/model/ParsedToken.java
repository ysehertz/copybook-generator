package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class ParsedToken {

    private ParsedTokenType type = ParsedTokenType.CJK_CHAR;
    private String text = "";
    private List<GlyphResource> glyphs = new ArrayList<>();

    public ParsedTokenType getType() {
        return type;
    }

    public void setType(ParsedTokenType type) {
        this.type = type;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<GlyphResource> getGlyphs() {
        return glyphs;
    }

    public void setGlyphs(List<GlyphResource> glyphs) {
        this.glyphs = glyphs;
    }
}
