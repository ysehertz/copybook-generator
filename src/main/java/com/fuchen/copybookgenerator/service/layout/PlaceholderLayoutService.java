package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GlyphResource;
import com.fuchen.copybookgenerator.model.LayoutLine;
import com.fuchen.copybookgenerator.model.LayoutPage;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.ParsedLine;
import com.fuchen.copybookgenerator.model.ParsedToken;
import com.fuchen.copybookgenerator.model.ParsedTokenType;
import com.fuchen.copybookgenerator.model.ParsedText;
import com.fuchen.copybookgenerator.model.PlacedGlyph;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PlaceholderLayoutService implements LayoutService {

    private static final int MIN_DRAW_SIZE = 1;

    private final CopybookProperties copybookProperties;
    private final RequestFontSizeLayoutParamsResolver requestFontSizeLayoutParamsResolver;

    public PlaceholderLayoutService(CopybookProperties copybookProperties) {
        this(copybookProperties, new RequestFontSizeLayoutParamsResolver());
    }

    @Autowired
    public PlaceholderLayoutService(CopybookProperties copybookProperties,
                                    RequestFontSizeLayoutParamsResolver requestFontSizeLayoutParamsResolver) {
        this.copybookProperties = copybookProperties;
        this.requestFontSizeLayoutParamsResolver = requestFontSizeLayoutParamsResolver;
    }

    @Override
    public LayoutPlan plan(GenerateRequest request, DictionaryScanResult dictionaryScanResult) {
        RequestFontSizeLayoutParams fontSizeLayoutParams =
                requestFontSizeLayoutParamsResolver.resolve(request.getStyle(), request.getFontSizeLevel());
        LayoutPlan layoutPlan = new LayoutPlan();
        layoutPlan.setStyle(request.getStyle());
        layoutPlan.setPageWidth(copybookProperties.getPageWidth());
        layoutPlan.setPageHeight(copybookProperties.getPageHeight());
        layoutPlan.setContentX(copybookProperties.getMarginLeft());
        layoutPlan.setContentY(copybookProperties.getMarginTop());
        layoutPlan.setContentWidth(copybookProperties.getContentWidth());
        layoutPlan.setContentHeight(copybookProperties.getContentHeight());

        List<LayoutPage> pages = switch (request.getStyle()) {
            case STANDARD -> buildStandardPages(dictionaryScanResult.getParsedText(), layoutPlan, fontSizeLayoutParams);
            case COMPACT -> buildCompactPages(dictionaryScanResult.getParsedText(), layoutPlan, fontSizeLayoutParams);
        };

        if (pages.isEmpty()) {
            pages.add(createPage(1));
        }

        layoutPlan.setPages(pages);
        layoutPlan.setPageCount(pages.size());
        return layoutPlan;
    }

    private List<LayoutPage> buildStandardPages(ParsedText parsedText,
                                                LayoutPlan layoutPlan,
                                                RequestFontSizeLayoutParams fontSizeLayoutParams) {
        StandardFontSizePreset standardPreset = fontSizeLayoutParams.standardPreset();
        int cellSize = standardPreset.cellSize();
        int columnsPerLine = Math.max(1, layoutPlan.getContentWidth() / cellSize);
        int rowsPerPage = Math.max(1, layoutPlan.getContentHeight() / cellSize);
        LayoutState state = new LayoutState(layoutPlan, rowsPerPage, cellSize);

        for (ParsedLine parsedLine : safeLines(parsedText)) {
            List<List<GlyphResource>> segments = splitStandardSegments(parsedLine.getGlyphs(), columnsPerLine);
            for (int segmentIndex = 0; segmentIndex < segments.size(); segmentIndex++) {
                boolean manualBreak = segmentIndex == segments.size() - 1 && parsedLine.isEndedByManualBreak();
                LayoutLine layoutLine = state.nextLine(cellSize, manualBreak);
                List<GlyphResource> segment = segments.get(segmentIndex);
                for (int columnIndex = 0; columnIndex < segment.size(); columnIndex++) {
                    GlyphResource glyph = segment.get(columnIndex);
                    int slotX = layoutPlan.getContentX() + (columnIndex * cellSize);
                    int slotY = layoutLine.getY();
                    Bounds drawBounds = calculateStandardDrawBounds(
                            glyph,
                            slotX,
                            slotY,
                            cellSize,
                            cellSize,
                            fontSizeLayoutParams
                    );
                    PlacedGlyph placedGlyph = toPlacedGlyph(
                            glyph,
                            slotX,
                            slotY,
                            cellSize,
                            cellSize,
                            drawBounds
                    );
                    layoutLine.getPlacedGlyphs().add(placedGlyph);
                }
                layoutLine.setWidth(segment.size() * cellSize);
            }
        }

        return state.pages();
    }

    private List<LayoutPage> buildCompactPages(ParsedText parsedText,
                                               LayoutPlan layoutPlan,
                                               RequestFontSizeLayoutParams fontSizeLayoutParams) {
        CompactFontSizePreset compactPreset = fontSizeLayoutParams.compactPreset();
        int lineHeight = compactPreset.glyphHeight();
        int linePitch = lineHeight + compactPreset.lineSpacing();
        int glyphSpacing = compactPreset.glyphSpacing();
        int rowsPerPage = Math.max(1, layoutPlan.getContentHeight() / linePitch);
        LayoutState state = new LayoutState(layoutPlan, rowsPerPage, linePitch);

        for (ParsedLine parsedLine : safeLines(parsedText)) {
            List<List<ParsedToken>> segments = splitCompactSegments(
                    compactTokens(parsedLine),
                    layoutPlan.getContentWidth(),
                    glyphSpacing,
                    fontSizeLayoutParams
            );
            for (int segmentIndex = 0; segmentIndex < segments.size(); segmentIndex++) {
                boolean manualBreak = segmentIndex == segments.size() - 1 && parsedLine.isEndedByManualBreak();
                LayoutLine layoutLine = state.nextLine(lineHeight, manualBreak);
                List<ParsedToken> segment = segments.get(segmentIndex);
                int xCursor = layoutPlan.getContentX();
                ParsedToken previousToken = null;
                for (ParsedToken token : segment) {
                    if (previousToken != null) {
                        xCursor += compactTokenSpacing(previousToken, token, glyphSpacing);
                    }
                    int innerSpacing = compactInnerSpacing(token, fontSizeLayoutParams);
                    double horizontalPaddingRatio = compactHorizontalPaddingRatio(token);
                    for (int glyphIndex = 0; glyphIndex < token.getGlyphs().size(); glyphIndex++) {
                        GlyphResource glyph = token.getGlyphs().get(glyphIndex);
                        if (glyphIndex > 0) {
                            xCursor += innerSpacing;
                        }
                        Bounds compactBounds = calculateCompactBounds(
                                glyph,
                                xCursor,
                                layoutLine.getY(),
                                lineHeight,
                                fontSizeLayoutParams,
                                horizontalPaddingRatio
                        );
                        PlacedGlyph placedGlyph = toPlacedGlyph(glyph, compactBounds.slotX(), compactBounds.slotY(),
                                compactBounds.slotWidth(), compactBounds.slotHeight(), compactBounds);
                        layoutLine.getPlacedGlyphs().add(placedGlyph);
                        xCursor += compactBounds.slotWidth();
                    }
                    previousToken = token;
                }
                layoutLine.setWidth(Math.max(0, xCursor - layoutPlan.getContentX()));
            }
        }

        return state.pages();
    }

    private List<List<GlyphResource>> splitStandardSegments(List<GlyphResource> glyphs, int columnsPerLine) {
        List<List<GlyphResource>> segments = new ArrayList<>();
        if (glyphs.isEmpty()) {
            segments.add(new ArrayList<>());
            return segments;
        }

        for (int start = 0; start < glyphs.size(); start += columnsPerLine) {
            int end = Math.min(glyphs.size(), start + columnsPerLine);
            segments.add(new ArrayList<>(glyphs.subList(start, end)));
        }
        return segments;
    }

    private List<List<ParsedToken>> splitCompactSegments(List<ParsedToken> tokens,
                                                         int availableWidth,
                                                         int glyphSpacing,
                                                         RequestFontSizeLayoutParams fontSizeLayoutParams) {
        List<List<ParsedToken>> segments = new ArrayList<>();
        if (tokens.isEmpty()) {
            segments.add(new ArrayList<>());
            return segments;
        }

        List<ParsedToken> currentSegment = new ArrayList<>();
        int currentWidth = 0;
        for (ParsedToken token : tokens) {
            if (token.getGlyphs().isEmpty()) {
                continue;
            }
            int tokenWidth = tokenWidth(token, fontSizeLayoutParams);
            int candidateWidth = currentSegment.isEmpty()
                    ? tokenWidth
                    : currentWidth + compactTokenSpacing(currentSegment.get(currentSegment.size() - 1), token, glyphSpacing) + tokenWidth;

            if (!currentSegment.isEmpty() && candidateWidth > availableWidth) {
                segments.add(currentSegment);
                currentSegment = new ArrayList<>();
                currentWidth = 0;
            }

            if (currentSegment.isEmpty() && tokenWidth > availableWidth) {
                splitOversizedCompactToken(token, availableWidth, glyphSpacing, fontSizeLayoutParams, segments);
                continue;
            }

            currentSegment.add(token);
            currentWidth = currentSegmentWidth(currentSegment, glyphSpacing, fontSizeLayoutParams);
        }

        if (!currentSegment.isEmpty() || segments.isEmpty()) {
            segments.add(currentSegment);
        }
        return segments;
    }

    private List<ParsedToken> compactTokens(ParsedLine parsedLine) {
        if (parsedLine.getTokens() != null && !parsedLine.getTokens().isEmpty()) {
            return parsedLine.getTokens();
        }
        List<ParsedToken> tokens = new ArrayList<>();
        for (GlyphResource glyph : parsedLine.getGlyphs()) {
            ParsedToken token = new ParsedToken();
            token.setText(glyph.getCharacter());
            token.getGlyphs().add(glyph);
            tokens.add(token);
        }
        return tokens;
    }

    private void splitOversizedCompactToken(ParsedToken token,
                                            int availableWidth,
                                            int glyphSpacing,
                                            RequestFontSizeLayoutParams fontSizeLayoutParams,
                                            List<List<ParsedToken>> segments) {
        List<GlyphResource> currentGlyphs = new ArrayList<>();
        int currentWidth = 0;
        int innerSpacing = compactInnerSpacing(token, fontSizeLayoutParams);
        for (GlyphResource glyph : token.getGlyphs()) {
            int glyphWidth = glyphSlotWidth(glyph, fontSizeLayoutParams, compactHorizontalPaddingRatio(token));
            int candidateWidth = currentGlyphs.isEmpty()
                    ? glyphWidth
                    : currentWidth + innerSpacing + glyphWidth;
            if (!currentGlyphs.isEmpty() && candidateWidth > availableWidth) {
                segments.add(List.of(copyToken(token, currentGlyphs)));
                currentGlyphs = new ArrayList<>();
                currentWidth = 0;
            }
            currentGlyphs.add(glyph);
            currentWidth = currentTokenWidth(
                    currentGlyphs,
                    innerSpacing,
                    fontSizeLayoutParams,
                    compactHorizontalPaddingRatio(token)
            );
        }
        if (!currentGlyphs.isEmpty()) {
            segments.add(List.of(copyToken(token, currentGlyphs)));
        }
    }

    private int tokenWidth(ParsedToken token, RequestFontSizeLayoutParams fontSizeLayoutParams) {
        return currentTokenWidth(
                token.getGlyphs(),
                compactInnerSpacing(token, fontSizeLayoutParams),
                fontSizeLayoutParams,
                compactHorizontalPaddingRatio(token)
        );
    }

    private int currentSegmentWidth(List<ParsedToken> tokens, int glyphSpacing, RequestFontSizeLayoutParams fontSizeLayoutParams) {
        int width = 0;
        for (int index = 0; index < tokens.size(); index++) {
            if (index > 0) {
                width += compactTokenSpacing(tokens.get(index - 1), tokens.get(index), glyphSpacing);
            }
            width += tokenWidth(tokens.get(index), fontSizeLayoutParams);
        }
        return width;
    }

    private int currentTokenWidth(List<GlyphResource> glyphs,
                                  int innerSpacing,
                                  RequestFontSizeLayoutParams fontSizeLayoutParams,
                                  double horizontalPaddingRatio) {
        int width = 0;
        for (int index = 0; index < glyphs.size(); index++) {
            if (index > 0) {
                width += innerSpacing;
            }
            width += glyphSlotWidth(glyphs.get(index), fontSizeLayoutParams, horizontalPaddingRatio);
        }
        return width;
    }

    private int glyphSlotWidth(GlyphResource glyph,
                               RequestFontSizeLayoutParams fontSizeLayoutParams,
                               double horizontalPaddingRatio) {
        return calculateCompactBounds(
                glyph,
                0,
                0,
                fontSizeLayoutParams.compactPreset().glyphHeight(),
                fontSizeLayoutParams,
                horizontalPaddingRatio
        ).slotWidth();
    }

    private int compactInnerSpacing(ParsedToken token, RequestFontSizeLayoutParams fontSizeLayoutParams) {
        if (token.getType() == ParsedTokenType.LATIN_WORD) {
            CompactFontSizePreset compactPreset = fontSizeLayoutParams.compactPreset();
            return Math.max(-compactPreset.glyphSpacing(),
                    compactPreset.glyphSpacing() + compactPreset.latinInnerSpacingAdjust());
        }
        return fontSizeLayoutParams.compactPreset().glyphSpacing();
    }

    private int compactTokenSpacing(ParsedToken previousToken, ParsedToken currentToken, int glyphSpacing) {
        if (previousToken.getType() == ParsedTokenType.LATIN_WORD || currentToken.getType() == ParsedTokenType.LATIN_WORD) {
            return Math.max(1, (int) Math.round(glyphSpacing * 0.55d));
        }
        return glyphSpacing;
    }

    private double compactHorizontalPaddingRatio(ParsedToken token) {
        if (token.getType() == ParsedTokenType.LATIN_WORD) {
            return 0.0d;
        }
        return copybookProperties.getCompactPaddingRatio();
    }

    private ParsedToken copyToken(ParsedToken source, List<GlyphResource> glyphs) {
        ParsedToken token = new ParsedToken();
        token.setType(source.getType());
        token.setText(source.getText());
        token.setGlyphs(new ArrayList<>(glyphs));
        return token;
    }

    private List<ParsedLine> safeLines(ParsedText parsedText) {
        List<ParsedLine> lines = parsedText == null ? null : parsedText.getLines();
        if (lines == null || lines.isEmpty()) {
            return List.of(new ParsedLine());
        }
        return lines;
    }

    private LayoutPage createPage(int pageNumber) {
        LayoutPage page = new LayoutPage();
        page.setPageNumber(pageNumber);
        return page;
    }

    private PlacedGlyph toPlacedGlyph(GlyphResource glyph, int slotX, int slotY, int slotWidth, int slotHeight, Bounds drawBounds) {
        PlacedGlyph placedGlyph = new PlacedGlyph();
        placedGlyph.setCharacter(glyph.getCharacter());
        placedGlyph.setImagePath(glyph.getImagePath());
        placedGlyph.setSlotX(slotX);
        placedGlyph.setSlotY(slotY);
        placedGlyph.setSlotWidth(slotWidth);
        placedGlyph.setSlotHeight(slotHeight);
        placedGlyph.setDrawX(drawBounds.drawX());
        placedGlyph.setDrawY(drawBounds.drawY());
        placedGlyph.setDrawWidth(drawBounds.drawWidth());
        placedGlyph.setDrawHeight(drawBounds.drawHeight());
        placedGlyph.setStyle(glyph.getStyle());
        placedGlyph.setSourceType(glyph.getSourceType());
        return placedGlyph;
    }

    private Bounds calculateStandardDrawBounds(GlyphResource glyph,
                                               int slotX,
                                               int slotY,
                                               int slotWidth,
                                               int slotHeight,
                                               RequestFontSizeLayoutParams fontSizeLayoutParams) {
        double paddingRatio = fontSizeLayoutParams.standardPreset().paddingRatio();
        int horizontalPadding = Math.max(0, (int) Math.round(slotWidth * paddingRatio));
        int verticalPadding = Math.max(0, (int) Math.round(slotHeight * paddingRatio));
        int maxDrawWidth = Math.max(MIN_DRAW_SIZE, slotWidth - (horizontalPadding * 2));
        int maxDrawHeight = Math.max(MIN_DRAW_SIZE, slotHeight - (verticalPadding * 2));
        int drawWidth = scaleWidth(glyph, maxDrawHeight, maxDrawWidth);
        int drawHeight = scaleHeight(glyph, drawWidth, maxDrawHeight);
        int drawX = slotX + ((slotWidth - drawWidth) / 2);
        int drawY = slotY + ((slotHeight - drawHeight) / 2);
        return new Bounds(slotX, slotY, slotWidth, slotHeight, drawX, drawY, drawWidth, drawHeight);
    }

    private Bounds calculateCompactBounds(GlyphResource glyph,
                                          int slotX,
                                          int slotY,
                                          int slotHeight,
                                          RequestFontSizeLayoutParams fontSizeLayoutParams,
                                          double horizontalPaddingRatio) {
        CompactFontSizePreset compactPreset = fontSizeLayoutParams.compactPreset();
        int verticalPadding = Math.max(0, (int) Math.round(slotHeight * copybookProperties.getCompactPaddingRatio()));
        int horizontalPadding = Math.max(0, (int) Math.round(slotHeight * horizontalPaddingRatio));
        int maxDrawHeight = Math.max(MIN_DRAW_SIZE, slotHeight - (verticalPadding * 2));
        int targetDrawHeight = Math.min(
                Math.max(MIN_DRAW_SIZE, compactPreset.targetGlyphHeight()),
                maxDrawHeight
        );
        int drawWidth = scaleWidth(glyph, targetDrawHeight, Integer.MAX_VALUE);
        int slotWidth = Math.max(drawWidth + (horizontalPadding * 2), MIN_DRAW_SIZE);
        int drawX = slotX + horizontalPadding;
        int inferredBottomPadding = (int) Math.round(slotHeight * compactPreset.verticalAlignOffsetRatio());
        int minDrawY = slotY;
        int maxDrawY = Math.max(slotY, (slotY + slotHeight) - targetDrawHeight);
        int drawY = Math.max(minDrawY, Math.min(maxDrawY,
                (slotY + slotHeight) - targetDrawHeight - inferredBottomPadding));
        return new Bounds(slotX, slotY, slotWidth, slotHeight, drawX, drawY, drawWidth, targetDrawHeight);
    }

    private int scaleWidth(GlyphResource glyph, int targetHeight, int maxWidth) {
        double scaledWidth = glyph.getWidth() * (targetHeight / (double) Math.max(MIN_DRAW_SIZE, glyph.getHeight()));
        return Math.max(MIN_DRAW_SIZE, Math.min(maxWidth, (int) Math.round(scaledWidth)));
    }

    private int scaleHeight(GlyphResource glyph, int targetWidth, int maxHeight) {
        double scaledHeight = glyph.getHeight() * (targetWidth / (double) Math.max(MIN_DRAW_SIZE, glyph.getWidth()));
        return Math.max(MIN_DRAW_SIZE, Math.min(maxHeight, (int) Math.round(scaledHeight)));
    }

    private final class LayoutState {

        private final LayoutPlan layoutPlan;
        private final List<LayoutPage> pages = new ArrayList<>();
        private final int rowsPerPage;
        private final int linePitch;
        private int currentRow;
        private int nextPageNumber = 1;
        private int nextLineIndex;
        private LayoutPage currentPage;

        private LayoutState(LayoutPlan layoutPlan, int rowsPerPage, int linePitch) {
            this.layoutPlan = layoutPlan;
            this.rowsPerPage = rowsPerPage;
            this.linePitch = linePitch;
        }

        private LayoutLine nextLine(int lineHeight, boolean manualBreak) {
            if (currentPage == null || currentRow >= rowsPerPage) {
                currentPage = createPage(nextPageNumber++);
                pages.add(currentPage);
                currentRow = 0;
            }

            LayoutLine layoutLine = new LayoutLine();
            layoutLine.setLineIndex(nextLineIndex++);
            layoutLine.setPageNumber(currentPage.getPageNumber());
            layoutLine.setX(layoutPlan.getContentX());
            layoutLine.setY(layoutPlan.getContentY() + (currentRow * linePitch));
            layoutLine.setHeight(lineHeight);
            layoutLine.setManualBreakTerminated(manualBreak);
            currentPage.getLines().add(layoutLine);
            currentRow++;
            return layoutLine;
        }

        private List<LayoutPage> pages() {
            return pages;
        }
    }

    private record Bounds(
            int slotX,
            int slotY,
            int slotWidth,
            int slotHeight,
            int drawX,
            int drawY,
            int drawWidth,
            int drawHeight
    ) {
    }
}
