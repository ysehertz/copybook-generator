package com.fuchen.copybookgenerator.service.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GlyphResource;
import com.fuchen.copybookgenerator.model.GlyphSourceType;
import com.fuchen.copybookgenerator.model.ParsedToken;
import com.fuchen.copybookgenerator.model.OutputFormat;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileSystemDictionaryServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldResolveBothStylesFromLayoutEngineDirectoryWhenEnabled() throws IOException {
        CopybookProperties properties = createProperties(true);
        writeGlyph(properties.getResourceRoot().resolve(properties.getLayoutEngineDir()).resolve("你.png"), 188, 300);
        FileSystemDictionaryService service = createDictionaryService(properties);

        Optional<GlyphResource> standardGlyph = service.findGlyphResource(CopybookStyle.STANDARD, "你");
        Optional<GlyphResource> compactGlyph = service.findGlyphResource(CopybookStyle.COMPACT, "你");

        assertEquals(properties.getResourceRoot().resolve(properties.getLayoutEngineDir()), properties.resolveGlyphDirectory(CopybookStyle.STANDARD));
        assertEquals(properties.getResourceRoot().resolve(properties.getLayoutEngineDir()), properties.resolveGlyphDirectory(CopybookStyle.COMPACT));
        assertTrue(standardGlyph.isPresent());
        assertTrue(compactGlyph.isPresent());
        assertEquals(188, standardGlyph.get().getWidth());
        assertEquals(300, standardGlyph.get().getHeight());
        assertEquals(188, compactGlyph.get().getWidth());
        assertEquals(300, compactGlyph.get().getHeight());
        assertTrue(standardGlyph.get().getImagePath().contains("layout_engine_chars"));
        assertTrue(compactGlyph.get().getImagePath().contains("layout_engine_chars"));
    }

    @Test
    void shouldResolveLegacyDirectoriesWhenLayoutEngineDisabled() throws IOException {
        CopybookProperties properties = createProperties(false);
        writeGlyph(properties.getResourceRoot().resolve(properties.getStandardDir()).resolve("你.png"), 350, 350);
        writeGlyph(properties.getResourceRoot().resolve(properties.getCompactDir()).resolve("你.png"), 120, 350);
        FileSystemDictionaryService service = createDictionaryService(properties);

        Optional<GlyphResource> standardGlyph = service.findGlyphResource(CopybookStyle.STANDARD, "你");
        Optional<GlyphResource> compactGlyph = service.findGlyphResource(CopybookStyle.COMPACT, "你");

        assertEquals(properties.getResourceRoot().resolve(properties.getStandardDir()), properties.resolveGlyphDirectory(CopybookStyle.STANDARD));
        assertEquals(properties.getResourceRoot().resolve(properties.getCompactDir()), properties.resolveGlyphDirectory(CopybookStyle.COMPACT));
        assertTrue(standardGlyph.isPresent());
        assertTrue(compactGlyph.isPresent());
        assertEquals(350, standardGlyph.get().getWidth());
        assertEquals(350, standardGlyph.get().getHeight());
        assertEquals(120, compactGlyph.get().getWidth());
        assertEquals(350, compactGlyph.get().getHeight());
        assertTrue(standardGlyph.get().getImagePath().contains("transparent_chars"));
        assertTrue(compactGlyph.get().getImagePath().contains("dynamic_width_chars_30"));
    }

    @Test
    void shouldKeepMissingCharStatisticsStableInLayoutEngineMode() throws IOException {
        CopybookProperties properties = createProperties(true);
        writeGlyph(properties.getResourceRoot().resolve(properties.getLayoutEngineDir()).resolve("你.png"), 200, 300);
        FileSystemDictionaryService service = createDictionaryService(properties);

        DictionaryScanResult result = service.scan(request("你A你B"));

        assertIterableEquals(java.util.List.of("你", "A", "你", "B"), result.getRenderableChars());
        assertIterableEquals(java.util.List.of(), result.getMissingChars());
        assertEquals(0, result.getSkippedCharCount());
        assertEquals(4, result.getRenderableGlyphs().size());
        assertFalse(result.getRenderableGlyphs().isEmpty());
        assertEquals(300, result.getRenderableGlyphs().get(0).getHeight());
        assertEquals(GlyphSourceType.FALLBACK, result.getRenderableGlyphs().get(1).getSourceType());
    }

    @Test
    void shouldPreferDictionaryGlyphBeforeFallback() throws IOException {
        CopybookProperties properties = createProperties(true);
        writeGlyph(properties.getResourceRoot().resolve(properties.getLayoutEngineDir()).resolve("A.png"), 188, 300);
        FileSystemDictionaryService service = createDictionaryService(properties);

        Optional<GlyphResource> glyph = service.findGlyphResource(CopybookStyle.STANDARD, "A");

        assertTrue(glyph.isPresent());
        assertEquals(GlyphSourceType.DICTIONARY, glyph.get().getSourceType());
        assertTrue(glyph.get().getImagePath().contains("layout_engine_chars"));
        assertEquals(188, glyph.get().getWidth());
    }

    @Test
    void shouldUseFallbackForWhitelistedAsciiWhenDictionaryMisses() throws IOException {
        CopybookProperties properties = createProperties(true);
        FileSystemDictionaryService service = createDictionaryService(properties);

        Optional<GlyphResource> glyph = service.findGlyphResource(CopybookStyle.STANDARD, "A");

        assertTrue(glyph.isPresent());
        assertEquals(GlyphSourceType.FALLBACK, glyph.get().getSourceType());
        assertEquals(properties.getFallbackCanvasHeight(), glyph.get().getHeight());
        assertTrue(glyph.get().getWidth() > 1);
        assertTrue(glyph.get().getImagePath().contains("fallback-cache"));
        assertTrue(Files.isRegularFile(Path.of(glyph.get().getImagePath())));
    }

    @Test
    void shouldKeepUnsupportedCharactersMissingWhenOutsideFallbackWhitelist() throws IOException {
        CopybookProperties properties = createProperties(true);
        FileSystemDictionaryService service = createDictionaryService(properties);

        DictionaryScanResult result = service.scan(request("你ΩA"));

        assertIterableEquals(java.util.List.of("A"), result.getRenderableChars());
        assertIterableEquals(java.util.List.of("你", "Ω"), result.getMissingChars());
        assertEquals(2, result.getSkippedCharCount());
    }

    @Test
    void shouldGroupCompactEnglishWordTokensByPlanRules() throws IOException {
        CopybookProperties properties = createProperties(true);
        FileSystemDictionaryService service = createDictionaryService(properties);

        DictionaryScanResult result = service.scan(request("hello abc123 co-op don't I’m", CopybookStyle.COMPACT));
        java.util.List<ParsedToken> tokens = result.getParsedText().getLines().get(0).getTokens();

        assertEquals(java.util.List.of("hello", "abc123", "co-op", "don't", "I’m"),
                tokens.stream().map(ParsedToken::getText).toList());
    }

    @Test
    void shouldSplitCompactEnglishWordBoundariesByPlanRules() throws IOException {
        CopybookProperties properties = createProperties(true);
        writeGlyph(properties.getResourceRoot().resolve(properties.getLayoutEngineDir()).resolve("中.png"), 188, 300);
        writeGlyph(properties.getResourceRoot().resolve(properties.getLayoutEngineDir()).resolve("文.png"), 188, 300);
        writeGlyph(properties.getResourceRoot().resolve(properties.getLayoutEngineDir()).resolve("世.png"), 188, 300);
        writeGlyph(properties.getResourceRoot().resolve(properties.getLayoutEngineDir()).resolve("界.png"), 188, 300);
        FileSystemDictionaryService service = createDictionaryService(properties);

        DictionaryScanResult result = service.scan(request("word- -word rock--n-roll hello,world foo/bar 中文hello世界", CopybookStyle.COMPACT));
        java.util.List<String> tokenTexts = result.getParsedText().getLines().get(0).getTokens().stream()
                .map(ParsedToken::getText)
                .toList();

        assertEquals(
                java.util.List.of("word", "-", "-", "word", "rock", "-", "-", "n-roll", "hello", ",", "world", "foo", "/", "bar", "中", "文", "hello", "世", "界"),
                tokenTexts
        );
    }

    @Test
    void shouldKeepCompactFallbackGlyphsInsideLatinWordTokenPerCharacter() throws IOException {
        CopybookProperties properties = createProperties(true);
        FileSystemDictionaryService service = createDictionaryService(properties);

        DictionaryScanResult result = service.scan(request("hello123", CopybookStyle.COMPACT));
        ParsedToken token = result.getParsedText().getLines().get(0).getTokens().get(0);

        assertEquals("hello123", token.getText());
        assertEquals(8, token.getGlyphs().size());
        assertTrue(token.getGlyphs().stream().allMatch(glyph -> glyph.getSourceType() == GlyphSourceType.FALLBACK));
    }

    @Test
    void shouldNotChangeStandardIntoWordTokens() throws IOException {
        CopybookProperties properties = createProperties(true);
        FileSystemDictionaryService service = createDictionaryService(properties);

        DictionaryScanResult result = service.scan(request("hello", CopybookStyle.STANDARD));

        assertTrue(result.getParsedText().getLines().get(0).getTokens().isEmpty());
        assertEquals(5, result.getParsedText().getLines().get(0).getGlyphs().size());
    }

    @Test
    void shouldReuseSingleFallbackPngAcrossStylesAndPracticeModes() throws IOException {
        CopybookProperties properties = createProperties(true);
        FileSystemDictionaryService service = createDictionaryService(properties);

        GlyphResource standardGlyph = service.findGlyphResource(CopybookStyle.STANDARD, "A").orElseThrow();
        GlyphResource compactGlyph = service.findGlyphResource(CopybookStyle.COMPACT, "A").orElseThrow();
        GlyphResource repeatGlyph = service.scan(request("AA")).getRenderableGlyphs().get(0);

        assertEquals(GlyphSourceType.FALLBACK, standardGlyph.getSourceType());
        assertEquals(standardGlyph.getImagePath(), compactGlyph.getImagePath());
        assertEquals(standardGlyph.getImagePath(), repeatGlyph.getImagePath());
        assertEquals(CopybookStyle.STANDARD, standardGlyph.getStyle());
        assertEquals(CopybookStyle.COMPACT, compactGlyph.getStyle());
    }

    @Test
    void shouldGenerateTransparentFallbackGlyphWithRealDimensions() throws IOException {
        CopybookProperties properties = createProperties(true);
        FileSystemDictionaryService service = createDictionaryService(properties);

        GlyphResource narrowGlyph = service.findGlyphResource(CopybookStyle.STANDARD, "!").orElseThrow();
        GlyphResource wideGlyph = service.findGlyphResource(CopybookStyle.STANDARD, "A").orElseThrow();
        BufferedImage image = ImageIO.read(Path.of(narrowGlyph.getImagePath()).toFile());

        assertEquals(properties.getFallbackCanvasHeight(), image.getHeight());
        assertEquals(narrowGlyph.getWidth(), image.getWidth());
        assertEquals(0, new Color(image.getRGB(0, 0), true).getAlpha());
        assertTrue(narrowGlyph.getWidth() < wideGlyph.getWidth());
    }

    @Test
    void shouldIgnoreMissingConfiguredFontFamiliesAndFallBackToRealFonts() throws IOException {
        CopybookProperties invalidFontProperties = createProperties(true);
        invalidFontProperties.setFallbackFontFamilies(java.util.List.of("Missing Font Family For Test", "SansSerif"));
        FileSystemDictionaryService invalidFontService = createDictionaryService(invalidFontProperties);

        CopybookProperties sansSerifOnlyProperties = createProperties(true);
        sansSerifOnlyProperties.setFallbackFontFamilies(java.util.List.of("SansSerif"));
        FileSystemDictionaryService sansSerifOnlyService = createDictionaryService(sansSerifOnlyProperties);

        GlyphResource invalidFontGlyph = invalidFontService.findGlyphResource(CopybookStyle.STANDARD, "A").orElseThrow();
        GlyphResource sansSerifGlyph = sansSerifOnlyService.findGlyphResource(CopybookStyle.STANDARD, "A").orElseThrow();

        assertEquals(GlyphSourceType.FALLBACK, invalidFontGlyph.getSourceType());
        assertEquals(sansSerifGlyph.getImagePath(), invalidFontGlyph.getImagePath());
    }

    private CopybookProperties createProperties(boolean useLayoutEngine) throws IOException {
        Path resourceRoot = Files.createDirectories(tempDir.resolve("resource"));
        Files.createDirectories(resourceRoot.resolve("transparent_chars"));
        Files.createDirectories(resourceRoot.resolve("dynamic_width_chars_30"));
        Files.createDirectories(resourceRoot.resolve("layout_engine_chars"));

        CopybookProperties properties = new CopybookProperties();
        properties.setResourceRoot(resourceRoot);
        properties.setGeneratedRoot(tempDir.resolve("generated"));
        properties.setFallbackCacheDir(tempDir.resolve("generated").resolve("fallback-cache"));
        properties.setUseLayoutEngine(useLayoutEngine);
        return properties;
    }

    private GenerateRequest request(String text) {
        return request(text, CopybookStyle.STANDARD);
    }

    private GenerateRequest request(String text, CopybookStyle style) {
        GenerateRequest request = new GenerateRequest();
        request.setText(text);
        request.setStyle(style);
        request.setOutputFormat(OutputFormat.PNG);
        return request;
    }

    private FileSystemDictionaryService createDictionaryService(CopybookProperties properties) {
        return new FileSystemDictionaryService(properties, new Java2dFontFallbackGlyphSource(properties));
    }

    private void writeGlyph(Path target, int width, int height) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setColor(new Color(0, 0, 0, 255));
            graphics.fillRect(Math.max(1, width / 8), Math.max(1, height / 8), Math.max(1, width * 3 / 4), Math.max(1, height * 3 / 4));
        } finally {
            graphics.dispose();
        }
        ImageIO.write(image, "png", target.toFile());
    }
}
