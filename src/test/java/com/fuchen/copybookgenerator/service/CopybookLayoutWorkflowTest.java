package com.fuchen.copybookgenerator.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GenerateResult;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.OutputFormat;
import com.fuchen.copybookgenerator.service.dictionary.FileSystemDictionaryService;
import com.fuchen.copybookgenerator.service.export.PlaceholderExportService;
import com.fuchen.copybookgenerator.service.layout.PlaceholderLayoutService;
import com.fuchen.copybookgenerator.service.render.PlaceholderRenderService;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CopybookLayoutWorkflowTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldParseChineseTextAndPreserveManualLineBreaks() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 350, 350),
                glyph("好", 350, 350)
        );
        FileSystemDictionaryService dictionaryService = new FileSystemDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("你 \t\n好", CopybookStyle.STANDARD);
        DictionaryScanResult scanResult = dictionaryService.scan(request);
        LayoutPlan layoutPlan = layoutService.plan(request, scanResult);

        assertEquals(List.of("你", "好"), scanResult.getRenderableChars());
        assertEquals(2, scanResult.getParsedText().getLines().size());
        assertEquals(2, layoutPlan.getPages().get(0).getLines().size());
        assertEquals("你", layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().get(0).getCharacter());
        assertEquals("好", layoutPlan.getPages().get(0).getLines().get(1).getPlacedGlyphs().get(0).getCharacter());
    }

    @Test
    void shouldDeduplicateMissingCharsAndCountSkippedOccurrences() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 350, 350),
                glyph("好", 350, 350)
        );
        FileSystemDictionaryService dictionaryService = new FileSystemDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);
        CopybookGenerationServiceImpl generationService = new CopybookGenerationServiceImpl(
                dictionaryService,
                layoutService,
                new PlaceholderRenderService(),
                new PlaceholderExportService()
        );

        GenerateResult result = generationService.generate(request("你A好A?", CopybookStyle.STANDARD));

        assertEquals(List.of("A", "?"), result.getMissingChars());
        assertEquals(3, result.getSkippedCharCount());
        assertEquals(1, result.getPageCount());
        assertEquals(List.of("/mock/preview/1"), result.getPreviewUrls());
    }

    @Test
    void shouldPaginateLongStandardText() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(glyph("你", 350, 350));
        FileSystemDictionaryService dictionaryService = new FileSystemDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("你".repeat(60), CopybookStyle.STANDARD);
        DictionaryScanResult scanResult = dictionaryService.scan(request);
        LayoutPlan layoutPlan = layoutService.plan(request, scanResult);

        assertEquals(2, layoutPlan.getPageCount());
        assertEquals(54, layoutPlan.getPages().get(0).getLines().stream()
                .mapToInt(line -> line.getPlacedGlyphs().size())
                .sum());
        assertEquals(6, layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().size());
    }

    @Test
    void shouldMakeCompactLayoutDifferentAndUseActualGlyphWidths() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 350, 350),
                glyph("好", 350, 350),
                compactGlyph("你", 120, 350),
                compactGlyph("好", 260, 350)
        );
        FileSystemDictionaryService dictionaryService = new FileSystemDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest standardRequest = request("你好", CopybookStyle.STANDARD);
        LayoutPlan standardPlan = layoutService.plan(standardRequest, dictionaryService.scan(standardRequest));

        GenerateRequest compactRequest = request("你好", CopybookStyle.COMPACT);
        LayoutPlan compactPlan = layoutService.plan(compactRequest, dictionaryService.scan(compactRequest));

        int standardSecondX = standardPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().get(1).getX();
        int compactSecondX = compactPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().get(1).getX();
        int compactFirstWidth = compactPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().get(0).getWidth();

        assertNotEquals(standardSecondX, compactSecondX);
        assertEquals(120, compactFirstWidth);
        assertEquals(properties.getMarginLeft() + 120 + properties.getCompactGlyphSpacing(), compactSecondX);
    }

    @Test
    void shouldWrapCompactLinesUsingActualWidth() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                compactGlyph("你", 1100, 350),
                compactGlyph("好", 1100, 350),
                compactGlyph("学", 200, 350)
        );
        FileSystemDictionaryService dictionaryService = new FileSystemDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("你好学", CopybookStyle.COMPACT);
        LayoutPlan layoutPlan = layoutService.plan(request, dictionaryService.scan(request));

        assertEquals(2, layoutPlan.getPages().get(0).getLines().size());
        assertEquals(1, layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().size());
        assertEquals(2, layoutPlan.getPages().get(0).getLines().get(1).getPlacedGlyphs().size());
        assertTrue(layoutPlan.getPages().get(0).getLines().get(1).getWidth() <= layoutPlan.getContentWidth());
    }

    private CopybookProperties createPropertiesWithGlyphs(TestGlyph... glyphs) throws IOException {
        Path resourceRoot = Files.createDirectories(tempDir.resolve("resource"));
        Path standardDir = Files.createDirectories(resourceRoot.resolve("transparent_chars"));
        Path compactDir = Files.createDirectories(resourceRoot.resolve("dynamic_width_chars_30"));

        for (TestGlyph glyph : glyphs) {
            Path targetDir = glyph.compact ? compactDir : standardDir;
            writeGlyph(targetDir.resolve(glyph.character + ".png"), glyph.width, glyph.height);
        }

        CopybookProperties properties = new CopybookProperties();
        properties.setResourceRoot(resourceRoot);
        return properties;
    }

    private void writeGlyph(Path target, int width, int height) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        ImageIO.write(image, "png", target.toFile());
    }

    private GenerateRequest request(String text, CopybookStyle style) {
        GenerateRequest request = new GenerateRequest();
        request.setText(text);
        request.setStyle(style);
        request.setOutputFormat(OutputFormat.PNG);
        return request;
    }

    private TestGlyph glyph(String character, int width, int height) {
        return new TestGlyph(character, width, height, false);
    }

    private TestGlyph compactGlyph(String character, int width, int height) {
        return new TestGlyph(character, width, height, true);
    }

    private record TestGlyph(String character, int width, int height, boolean compact) {
    }
}
