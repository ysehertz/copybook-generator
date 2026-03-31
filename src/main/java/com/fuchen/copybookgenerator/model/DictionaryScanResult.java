package com.fuchen.copybookgenerator.model;

import java.util.ArrayList;
import java.util.List;

public class DictionaryScanResult {

    private List<String> renderableChars = new ArrayList<>();
    private List<GlyphResource> renderableGlyphs = new ArrayList<>();
    private List<String> missingChars = new ArrayList<>();
    private int skippedCharCount;
    private ParsedText parsedText = new ParsedText();

    public List<String> getRenderableChars() {
        return renderableChars;
    }

    public void setRenderableChars(List<String> renderableChars) {
        this.renderableChars = renderableChars;
    }

    public List<GlyphResource> getRenderableGlyphs() {
        return renderableGlyphs;
    }

    public void setRenderableGlyphs(List<GlyphResource> renderableGlyphs) {
        this.renderableGlyphs = renderableGlyphs;
    }

    public List<String> getMissingChars() {
        return missingChars;
    }

    public void setMissingChars(List<String> missingChars) {
        this.missingChars = missingChars;
    }

    public int getSkippedCharCount() {
        return skippedCharCount;
    }

    public void setSkippedCharCount(int skippedCharCount) {
        this.skippedCharCount = skippedCharCount;
    }

    public ParsedText getParsedText() {
        return parsedText;
    }

    public void setParsedText(ParsedText parsedText) {
        this.parsedText = parsedText;
    }
}
