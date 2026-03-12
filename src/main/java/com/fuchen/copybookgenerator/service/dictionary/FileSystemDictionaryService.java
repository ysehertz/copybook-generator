package com.fuchen.copybookgenerator.service.dictionary;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GlyphResource;
import com.fuchen.copybookgenerator.model.GlyphSourceType;
import com.fuchen.copybookgenerator.model.ParsedLine;
import com.fuchen.copybookgenerator.model.ParsedToken;
import com.fuchen.copybookgenerator.model.ParsedText;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FileSystemDictionaryService implements DictionaryService {

    private final CopybookProperties copybookProperties;
    private final FallbackGlyphSource fallbackGlyphSource;
    private final CompactEnglishWordTokenizer compactEnglishWordTokenizer;
    private final ConcurrentMap<CopybookStyle, DictionaryIndex> indexCache = new ConcurrentHashMap<>();

    public FileSystemDictionaryService(CopybookProperties copybookProperties, FallbackGlyphSource fallbackGlyphSource) {
        this(copybookProperties, fallbackGlyphSource, new CompactEnglishWordTokenizer());
    }

    @Autowired
    public FileSystemDictionaryService(CopybookProperties copybookProperties,
                                       FallbackGlyphSource fallbackGlyphSource,
                                       CompactEnglishWordTokenizer compactEnglishWordTokenizer) {
        this.copybookProperties = copybookProperties;
        this.fallbackGlyphSource = fallbackGlyphSource;
        this.compactEnglishWordTokenizer = compactEnglishWordTokenizer;
    }

    @Override
    public DictionaryScanResult scan(GenerateRequest request) {
        DictionaryIndex dictionaryIndex = getOrCreateIndex(request.getStyle());
        List<String> renderableChars = new ArrayList<>();
        List<GlyphResource> renderableGlyphs = new ArrayList<>();
        Set<String> missingChars = new LinkedHashSet<>();
        ParsedText parsedText = new ParsedText();
        parsedText.setStyle(request.getStyle());
        List<ParsedLine> lines = new ArrayList<>();
        ParsedLine currentLine = new ParsedLine();
        int lineNumber = 0;
        currentLine.setLineNumber(lineNumber);
        lines.add(currentLine);
        int skippedCharCount = 0;
        String normalizedText = normalizeLineBreaks(Objects.requireNonNullElse(request.getText(), ""));

        if (request.getStyle() == CopybookStyle.COMPACT) {
            ScanState scanState = new ScanState(renderableChars, renderableGlyphs, missingChars);
            List<String> compactLines = splitLinesPreserveTrailingEmpty(normalizedText);
            for (int index = 0; index < compactLines.size(); index++) {
                String lineText = compactLines.get(index);
                List<ParsedToken> parsedTokens = compactEnglishWordTokenizer.tokenize(lineText);
                for (ParsedToken parsedToken : parsedTokens) {
                    populateToken(dictionaryIndex, request.getStyle(), parsedToken, currentLine, scanState);
                }
                if (index < compactLines.size() - 1) {
                    currentLine.setEndedByManualBreak(true);
                    ParsedLine nextLine = new ParsedLine();
                    nextLine.setLineNumber(++lineNumber);
                    lines.add(nextLine);
                    currentLine = nextLine;
                }
            }
            skippedCharCount = scanState.skippedCharCount;
        } else {
            for (int offset = 0; offset < normalizedText.length();) {
                int codePoint = normalizedText.codePointAt(offset);
                offset += Character.charCount(codePoint);

                if (codePoint == '\n') {
                    currentLine.setEndedByManualBreak(true);
                    ParsedLine nextLine = new ParsedLine();
                    nextLine.setLineNumber(++lineNumber);
                    lines.add(nextLine);
                    currentLine = nextLine;
                    continue;
                }

                if (shouldIgnore(codePoint)) {
                    continue;
                }

                String character = String.valueOf(Character.toChars(codePoint));
                Optional<GlyphResource> glyphResource = dictionaryIndex.findGlyph(character)
                        .or(() -> fallbackGlyphSource.findGlyph(character, request.getStyle()));
                if (glyphResource.isPresent()) {
                    GlyphResource glyph = glyphResource.get();
                    renderableChars.add(character);
                    renderableGlyphs.add(glyph);
                    currentLine.getGlyphs().add(glyph);
                } else {
                    missingChars.add(character);
                    skippedCharCount++;
                }
            }
        }

        parsedText.setLines(lines);

        DictionaryScanResult result = new DictionaryScanResult();
        result.setRenderableChars(renderableChars);
        result.setRenderableGlyphs(renderableGlyphs);
        result.setMissingChars(new ArrayList<>(missingChars));
        result.setSkippedCharCount(skippedCharCount);
        result.setParsedText(parsedText);
        return result;
    }

    @Override
    public Optional<GlyphResource> findGlyphResource(CopybookStyle style, String character) {
        return getOrCreateIndex(style).findGlyph(character)
                .or(() -> fallbackGlyphSource.findGlyph(character, style));
    }

    private DictionaryIndex getOrCreateIndex(CopybookStyle style) {
        return indexCache.computeIfAbsent(style, this::buildIndex);
    }

    private DictionaryIndex buildIndex(CopybookStyle style) {
        Path styleDirectory = copybookProperties.resolveGlyphDirectory(style).toAbsolutePath().normalize();
        if (!Files.isDirectory(styleDirectory)) {
            throw new IllegalStateException("字库目录不存在: " + styleDirectory);
        }

        Map<String, Path> glyphPaths = new ConcurrentHashMap<>();
        try (Stream<Path> stream = Files.list(styleDirectory)) {
            stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".png"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .forEach(path -> glyphPaths.putIfAbsent(extractCharacter(path), path.toAbsolutePath().normalize()));
        } catch (IOException ex) {
            throw new UncheckedIOException("扫描字库目录失败: " + styleDirectory, ex);
        }

        return new DictionaryIndex(style, glyphPaths);
    }

    private String normalizeLineBreaks(String text) {
        return text.replace("\r\n", "\n").replace('\r', '\n');
    }

    private boolean shouldIgnore(int codePoint) {
        return Character.isWhitespace(codePoint)
                || Character.isISOControl(codePoint)
                || Character.getType(codePoint) == Character.FORMAT;
    }

    private List<String> splitLinesPreserveTrailingEmpty(String text) {
        List<String> lines = new ArrayList<>();
        int start = 0;
        for (int index = 0; index < text.length(); index++) {
            if (text.charAt(index) == '\n') {
                lines.add(text.substring(start, index));
                start = index + 1;
            }
        }
        lines.add(text.substring(start));
        return lines;
    }

    private void populateToken(DictionaryIndex dictionaryIndex,
                               CopybookStyle style,
                               ParsedToken parsedToken,
                               ParsedLine currentLine,
                               ScanState scanState) {
        ParsedToken renderableToken = new ParsedToken();
        renderableToken.setType(parsedToken.getType());
        renderableToken.setText(parsedToken.getText());
        for (int offset = 0; offset < parsedToken.getText().length();) {
            int codePoint = parsedToken.getText().codePointAt(offset);
            offset += Character.charCount(codePoint);
            if (shouldIgnore(codePoint)) {
                continue;
            }
            String character = String.valueOf(Character.toChars(codePoint));
            Optional<GlyphResource> glyphResource = dictionaryIndex.findGlyph(character)
                    .or(() -> fallbackGlyphSource.findGlyph(character, style));
            if (glyphResource.isPresent()) {
                GlyphResource glyph = glyphResource.get();
                scanState.renderableChars.add(character);
                scanState.renderableGlyphs.add(glyph);
                currentLine.getGlyphs().add(glyph);
                renderableToken.getGlyphs().add(glyph);
            } else {
                scanState.missingChars.add(character);
                scanState.skippedCharCount++;
            }
        }
        if (!renderableToken.getGlyphs().isEmpty()) {
            currentLine.getTokens().add(renderableToken);
        }
    }

    private String extractCharacter(Path path) {
        String fileName = path.getFileName().toString();
        return fileName.substring(0, fileName.length() - 4);
    }

    private GlyphDimensions readDimensions(Path imagePath) {
        try {
            BufferedImage image = ImageIO.read(imagePath.toFile());
            if (image == null) {
                throw new IllegalStateException("无法读取字形图片: " + imagePath);
            }
            return new GlyphDimensions(image.getWidth(), image.getHeight());
        } catch (IOException ex) {
            throw new UncheckedIOException("读取字形尺寸失败: " + imagePath, ex);
        }
    }

    private final class DictionaryIndex {

        private final CopybookStyle style;
        private final Map<String, Path> glyphPaths;
        private final ConcurrentMap<String, GlyphResource> glyphCache = new ConcurrentHashMap<>();

        private DictionaryIndex(CopybookStyle style, Map<String, Path> glyphPaths) {
            this.style = style;
            this.glyphPaths = glyphPaths;
        }

        private Optional<GlyphResource> findGlyph(String character) {
            Path glyphPath = glyphPaths.get(character);
            if (glyphPath == null) {
                return Optional.empty();
            }

            GlyphResource glyphResource = glyphCache.computeIfAbsent(character, key -> {
                GlyphDimensions dimensions = readDimensions(glyphPath);
                GlyphResource glyph = new GlyphResource();
                glyph.setCharacter(character);
                glyph.setImagePath(glyphPath.toString());
                glyph.setWidth(dimensions.width());
                glyph.setHeight(dimensions.height());
                glyph.setStyle(style);
                glyph.setSourceType(GlyphSourceType.DICTIONARY);
                return glyph;
            });
            return Optional.of(glyphResource);
        }
    }

    private record GlyphDimensions(int width, int height) {
    }

    private static final class ScanState {
        private final List<String> renderableChars;
        private final List<GlyphResource> renderableGlyphs;
        private final Set<String> missingChars;
        private int skippedCharCount;

        private ScanState(List<String> renderableChars, List<GlyphResource> renderableGlyphs, Set<String> missingChars) {
            this.renderableChars = renderableChars;
            this.renderableGlyphs = renderableGlyphs;
            this.missingChars = missingChars;
        }
    }
}
