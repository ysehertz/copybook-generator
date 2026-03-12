package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class ParsedLine {

    private int lineNumber;
    private boolean endedByManualBreak;
    private List<GlyphResource> glyphs = new ArrayList<>();
    private List<ParsedToken> tokens = new ArrayList<>();

    public int getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public boolean isEndedByManualBreak() {
        return endedByManualBreak;
    }

    public void setEndedByManualBreak(boolean endedByManualBreak) {
        this.endedByManualBreak = endedByManualBreak;
    }

    public List<GlyphResource> getGlyphs() {
        return glyphs;
    }

    public void setGlyphs(List<GlyphResource> glyphs) {
        this.glyphs = glyphs;
    }

    public List<ParsedToken> getTokens() {
        return tokens;
    }

    public void setTokens(List<ParsedToken> tokens) {
        this.tokens = tokens;
    }
}
