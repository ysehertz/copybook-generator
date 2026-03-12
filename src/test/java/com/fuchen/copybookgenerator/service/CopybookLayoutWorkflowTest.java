package com.fuchen.copybookgenerator.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GenerateResult;
import com.fuchen.copybookgenerator.model.GlyphSourceType;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.OutputFormat;
import com.fuchen.copybookgenerator.model.PlacedGlyph;
import com.fuchen.copybookgenerator.model.PracticeMode;
import com.fuchen.copybookgenerator.service.dictionary.FileSystemDictionaryService;
import com.fuchen.copybookgenerator.service.dictionary.Java2dFontFallbackGlyphSource;
import com.fuchen.copybookgenerator.service.export.FileSystemExportService;
import com.fuchen.copybookgenerator.service.layout.PlaceholderLayoutService;
import com.fuchen.copybookgenerator.service.render.CopybookPageImageRenderer;
import com.fuchen.copybookgenerator.service.render.FileSystemRenderService;
import com.fuchen.copybookgenerator.service.storage.FileSystemTaskStorageService;
import com.fuchen.copybookgenerator.service.storage.TaskStorageService;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipInputStream;
import javax.imageio.ImageIO;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CopybookLayoutWorkflowTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldParseChineseTextAndPreserveManualLineBreaks() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 200, 300),
                glyph("好", 240, 300)
        );
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("你 \t\n好", CopybookStyle.STANDARD, OutputFormat.PNG);
        DictionaryScanResult scanResult = dictionaryService.scan(request);
        LayoutPlan layoutPlan = layoutService.plan(request, scanResult);

        assertEquals(List.of("你", "好"), scanResult.getRenderableChars());
        assertEquals(2, scanResult.getParsedText().getLines().size());
        assertEquals(2, layoutPlan.getPages().get(0).getLines().size());
        assertEquals("你", layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().get(0).getCharacter());
        assertEquals("好", layoutPlan.getPages().get(0).getLines().get(1).getPlacedGlyphs().get(0).getCharacter());
    }

    @Test
    void shouldDeduplicateMissingCharsAndReturnRealTaskInfo() throws IOException {
        TestServices services = createServices(
                glyph("你", 200, 300),
                glyph("好", 240, 300)
        );

        GenerateResult result = services.generationService()
                .generate(request("你A好A?", CopybookStyle.STANDARD, OutputFormat.PNG));

        assertTrue(result.isSuccess());
        assertEquals(List.of(), result.getMissingChars());
        assertEquals(0, result.getSkippedCharCount());
        assertEquals(1, result.getPageCount());
        assertNotEquals("demo-task", result.getTaskId());
        assertFalse(result.getPreviewUrls().get(0).startsWith("/mock/"));
        assertFalse(result.getDownloadUrl().startsWith("/mock/"));
    }

    @Test
    void shouldRenderWhitelistedEnglishAndPunctuationViaFallbackWithoutBreakingGeneration() throws IOException {
        TestServices services = createServices(glyph("你", 200, 300));

        GenerateResult result = services.generationService()
                .generate(request("ABC?!", CopybookStyle.STANDARD, OutputFormat.PNG));

        assertTrue(result.isSuccess());
        assertEquals(1, result.getPageCount());
        assertIterableEquals(List.of(), result.getMissingChars());
        assertEquals(0, result.getSkippedCharCount());
        assertEquals(1, result.getPreviewUrls().size());
        assertNotNull(result.getDownloadUrl());
    }

    @Test
    void shouldGenerateRealStandardPreviewAndPngDownload() throws IOException {
        TestServices services = createServices(
                glyph("你", 200, 300),
                glyph("好", 240, 300)
        );

        GenerateResult result = services.generationService()
                .generate(request("你好", CopybookStyle.STANDARD, OutputFormat.PNG));

        assertTrue(result.isSuccess());
        assertEquals(1, result.getPreviewUrls().size());
        Path previewPath = services.taskStorageService().resolvePreviewPath(result.getTaskId(), 1);
        Path downloadPath = services.taskStorageService().resolveDownloadPath(result.getTaskId(), "copybook.png");
        assertTrue(Files.isRegularFile(previewPath));
        assertTrue(Files.size(previewPath) > 0);
        assertTrue(Files.isRegularFile(downloadPath));
        assertTrue(Files.size(downloadPath) > 0);
    }

    @Test
    void shouldGenerateRealCompactPreview() throws IOException {
        TestServices services = createServices(
                glyph("你", 120, 300),
                glyph("好", 260, 300)
        );

        GenerateResult result = services.generationService()
                .generate(request("你好", CopybookStyle.COMPACT, OutputFormat.PNG));

        assertTrue(result.isSuccess());
        assertEquals(1, result.getPreviewUrls().size());
        Path previewPath = services.taskStorageService().resolvePreviewPath(result.getTaskId(), 1);
        assertTrue(Files.isRegularFile(previewPath));
        assertTrue(Files.size(previewPath) > 0);
    }

    @Test
    void shouldRenderTraceAndCopyDifferentlyForStandard() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 180, 300),
                glyph("好", 240, 300)
        );
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);
        CopybookPageImageRenderer renderer = new CopybookPageImageRenderer(properties);

        GenerateRequest traceRequest = request("你好", CopybookStyle.STANDARD, OutputFormat.PNG, PracticeMode.TRACE);
        LayoutPlan tracePlan = layoutService.plan(traceRequest, dictionaryService.scan(traceRequest));
        BufferedImage traceImage = renderer.renderPage(traceRequest, tracePlan, tracePlan.getPages().get(0));

        GenerateRequest copyRequest = request("你好", CopybookStyle.STANDARD, OutputFormat.PNG, PracticeMode.COPY);
        LayoutPlan copyPlan = layoutService.plan(copyRequest, dictionaryService.scan(copyRequest));
        BufferedImage copyImage = renderer.renderPage(copyRequest, copyPlan, copyPlan.getPages().get(0));

        assertFalse(imagesMatchInGlyphArea(traceImage, copyImage, tracePlan.getPages().get(0).getLines().get(0).getPlacedGlyphs()));
        assertTrue(averageDarkness(traceImage, tracePlan.getPages().get(0).getLines().get(0).getPlacedGlyphs())
                > averageDarkness(copyImage, copyPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs()) + 30.0d);
    }

    @Test
    void shouldRenderTraceAndCopyDifferentlyForCompact() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 120, 300),
                glyph("好", 260, 300)
        );
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);
        CopybookPageImageRenderer renderer = new CopybookPageImageRenderer(properties);

        GenerateRequest traceRequest = request("你好", CopybookStyle.COMPACT, OutputFormat.PNG, PracticeMode.TRACE);
        LayoutPlan tracePlan = layoutService.plan(traceRequest, dictionaryService.scan(traceRequest));
        BufferedImage traceImage = renderer.renderPage(traceRequest, tracePlan, tracePlan.getPages().get(0));

        GenerateRequest copyRequest = request("你好", CopybookStyle.COMPACT, OutputFormat.PNG, PracticeMode.COPY);
        LayoutPlan copyPlan = layoutService.plan(copyRequest, dictionaryService.scan(copyRequest));
        BufferedImage copyImage = renderer.renderPage(copyRequest, copyPlan, copyPlan.getPages().get(0));

        assertFalse(imagesMatchInGlyphArea(traceImage, copyImage, tracePlan.getPages().get(0).getLines().get(0).getPlacedGlyphs()));
        assertTrue(averageDarkness(traceImage, tracePlan.getPages().get(0).getLines().get(0).getPlacedGlyphs())
                > averageDarkness(copyImage, copyPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs()) + 30.0d);
    }

    @Test
    void shouldGenerateMultiplePreviewImagesAndZipForMultiPagePng() throws IOException {
        TestServices services = createServices(glyph("你", 200, 300));

        GenerateResult result = services.generationService()
                .generate(request("你".repeat(60), CopybookStyle.STANDARD, OutputFormat.PNG));

        assertTrue(result.isSuccess());
        assertEquals(2, result.getPageCount());
        assertEquals(2, result.getPreviewUrls().size());
        assertTrue(Files.isRegularFile(services.taskStorageService().resolvePreviewPath(result.getTaskId(), 1)));
        assertTrue(Files.isRegularFile(services.taskStorageService().resolvePreviewPath(result.getTaskId(), 2)));
        Path zipPath = services.taskStorageService().resolveDownloadPath(result.getTaskId(), "copybook.zip");
        assertTrue(Files.isRegularFile(zipPath));
        assertTrue(Files.size(zipPath) > 0);

        List<String> zipEntries = new ArrayList<>();
        try (ZipInputStream zipInputStream = new ZipInputStream(Files.newInputStream(zipPath))) {
            java.util.zip.ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                zipEntries.add(entry.getName());
            }
        }
        assertIterableEquals(List.of("page-1.png", "page-2.png"), zipEntries);
    }

    @Test
    void shouldExportPdfWithCorrectPageCount() throws IOException {
        TestServices services = createServices(glyph("你", 200, 300));

        GenerateResult result = services.generationService()
                .generate(request("你".repeat(60), CopybookStyle.STANDARD, OutputFormat.PDF, PracticeMode.COPY));

        assertTrue(result.isSuccess());
        Path pdfPath = services.taskStorageService().resolveDownloadPath(result.getTaskId(), "copybook.pdf");
        assertTrue(Files.isRegularFile(pdfPath));
        assertTrue(Files.size(pdfPath) > 0);

        try (PDDocument document = Loader.loadPDF(pdfPath.toFile())) {
            assertEquals(result.getPageCount(), document.getNumberOfPages());
        }
    }

    @Test
    void shouldPaginateLongStandardText() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(glyph("你", 200, 300));
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("你".repeat(60), CopybookStyle.STANDARD, OutputFormat.PNG);
        DictionaryScanResult scanResult = dictionaryService.scan(request);
        LayoutPlan layoutPlan = layoutService.plan(request, scanResult);

        assertEquals(2, layoutPlan.getPageCount());
        assertEquals(54, layoutPlan.getPages().get(0).getLines().stream()
                .mapToInt(line -> line.getPlacedGlyphs().size())
                .sum());
        assertEquals(6, layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().size());
    }

    @Test
    void shouldKeepEmptyLineForConsecutiveManualBreaks() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("第", 220, 300),
                glyph("一", 130, 300),
                glyph("行", 220, 300),
                glyph("再", 220, 300),
                glyph("下", 220, 300),
                glyph("一", 130, 300),
                glyph("行", 220, 300)
        );
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("第一行\n\n再下一行", CopybookStyle.STANDARD, OutputFormat.PNG);
        DictionaryScanResult scanResult = dictionaryService.scan(request);
        LayoutPlan layoutPlan = layoutService.plan(request, scanResult);

        assertEquals(3, scanResult.getParsedText().getLines().size());
        assertTrue(scanResult.getParsedText().getLines().get(1).getGlyphs().isEmpty());
        assertEquals(3, layoutPlan.getPages().get(0).getLines().size());
        assertTrue(layoutPlan.getPages().get(0).getLines().get(1).getPlacedGlyphs().isEmpty());
        assertTrue(layoutPlan.getPages().get(0).getLines().get(0).isManualBreakTerminated());
        assertTrue(layoutPlan.getPages().get(0).getLines().get(1).isManualBreakTerminated());
    }

    @Test
    void shouldMakeCompactLayoutDifferentAndUseActualGlyphWidths() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 120, 300),
                glyph("好", 260, 300)
        );
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest standardRequest = request("你好", CopybookStyle.STANDARD, OutputFormat.PNG);
        LayoutPlan standardPlan = layoutService.plan(standardRequest, dictionaryService.scan(standardRequest));

        GenerateRequest compactRequest = request("你好", CopybookStyle.COMPACT, OutputFormat.PNG);
        LayoutPlan compactPlan = layoutService.plan(compactRequest, dictionaryService.scan(compactRequest));

        PlacedGlyph standardFirstGlyph = standardPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().get(0);
        PlacedGlyph compactFirstGlyph = compactPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().get(0);
        PlacedGlyph compactSecondGlyph = compactPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().get(1);

        assertNotEquals(standardFirstGlyph.getSlotWidth(), compactFirstGlyph.getSlotWidth());
        assertEquals(120, compactFirstGlyph.getDrawWidth());
        assertEquals(properties.getMarginLeft() + compactFirstGlyph.getSlotWidth() + properties.getCompactGlyphSpacing(),
                compactSecondGlyph.getSlotX());
    }

    @Test
    void shouldWrapCompactLinesUsingActualWidth() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 1100, 300),
                glyph("好", 1100, 300),
                glyph("学", 200, 300)
        );
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("你好学", CopybookStyle.COMPACT, OutputFormat.PNG);
        LayoutPlan layoutPlan = layoutService.plan(request, dictionaryService.scan(request));

        assertEquals(2, layoutPlan.getPages().get(0).getLines().size());
        assertEquals(1, layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().size());
        assertEquals(2, layoutPlan.getPages().get(0).getLines().get(1).getPlacedGlyphs().size());
        assertTrue(layoutPlan.getPages().get(0).getLines().get(1).getWidth() <= layoutPlan.getContentWidth());
    }

    @Test
    void shouldPaginateCompactTextAcrossPages() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(glyph("你", 300, 300));
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request(("你\n").repeat(9), CopybookStyle.COMPACT, OutputFormat.PNG);
        LayoutPlan layoutPlan = layoutService.plan(request, dictionaryService.scan(request));

        assertEquals(2, layoutPlan.getPageCount());
        assertEquals(8, layoutPlan.getPages().get(0).getLines().size());
        assertEquals(2, layoutPlan.getPages().get(1).getLines().size());
    }

    @Test
    void shouldGenerateStableResultWhenAllCharactersAreMissing() throws IOException {
        TestServices services = createServices(glyph("你", 200, 300));

        GenerateResult result = services.generationService()
                .generate(request("ΩЖ🙂", CopybookStyle.STANDARD, OutputFormat.PDF));

        assertTrue(result.isSuccess());
        assertEquals(1, result.getPageCount());
        assertIterableEquals(List.of("Ω", "Ж", "🙂"), result.getMissingChars());
        assertEquals(3, result.getSkippedCharCount());
        assertEquals(1, result.getPreviewUrls().size());
        assertTrue(result.getDownloadUrl().endsWith("copybook.pdf"));
    }

    @Test
    void shouldUseFallbackGlyphsInMixedLayoutWithoutSpecialCaseBranches() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 180, 300),
                glyph("好", 240, 300)
        );
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("你A，好!", CopybookStyle.COMPACT, OutputFormat.PNG);
        DictionaryScanResult scanResult = dictionaryService.scan(request);
        LayoutPlan layoutPlan = layoutService.plan(request, scanResult);

        List<PlacedGlyph> glyphs = layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs();
        assertEquals(List.of(), scanResult.getMissingChars());
        assertEquals(5, glyphs.size());
        assertEquals(GlyphSourceType.DICTIONARY, glyphs.get(0).getSourceType());
        assertEquals(GlyphSourceType.FALLBACK, glyphs.get(1).getSourceType());
        assertEquals(GlyphSourceType.FALLBACK, glyphs.get(2).getSourceType());
        assertEquals(GlyphSourceType.DICTIONARY, glyphs.get(3).getSourceType());
        assertEquals(GlyphSourceType.FALLBACK, glyphs.get(4).getSourceType());
        glyphs.forEach(this::assertDrawWithinSlot);
        glyphs.forEach(this::assertLegacyDrawCompatibility);
        assertTrue(glyphs.get(1).getSlotWidth() > 0);
        assertTrue(glyphs.get(2).getSlotWidth() < glyphs.get(1).getSlotWidth());
    }

    @Test
    void shouldReuseFallbackPngAcrossStandardCompactTraceAndCopy() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(glyph("你", 180, 300));
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);

        GenerateRequest standardTrace = request("A", CopybookStyle.STANDARD, OutputFormat.PNG, PracticeMode.TRACE);
        GenerateRequest compactCopy = request("A", CopybookStyle.COMPACT, OutputFormat.PNG, PracticeMode.COPY);

        String standardPath = dictionaryService.scan(standardTrace).getRenderableGlyphs().get(0).getImagePath();
        String compactPath = dictionaryService.scan(compactCopy).getRenderableGlyphs().get(0).getImagePath();

        assertEquals(standardPath, compactPath);
    }

    @Test
    void shouldKeepChineseOnlyBaselineOnDictionaryGlyphs() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 180, 300),
                glyph("好", 240, 300)
        );
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("你好", CopybookStyle.STANDARD, OutputFormat.PNG);
        DictionaryScanResult scanResult = dictionaryService.scan(request);
        LayoutPlan layoutPlan = layoutService.plan(request, scanResult);

        assertTrue(scanResult.getRenderableGlyphs().stream().allMatch(glyph -> glyph.getSourceType() == GlyphSourceType.DICTIONARY));
        assertTrue(layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().stream()
                .allMatch(glyph -> glyph.getSourceType() == GlyphSourceType.DICTIONARY));
        assertEquals(properties.getStandardCellSize(), layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs().get(0).getSlotWidth());
    }

    @Test
    void shouldGenerateStandardSlotAndDrawBoundsFromLayoutEngineGlyphs() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 180, 300),
                glyph("好", 240, 300)
        );
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("你好", CopybookStyle.STANDARD, OutputFormat.PNG);
        LayoutPlan layoutPlan = layoutService.plan(request, dictionaryService.scan(request));

        List<PlacedGlyph> glyphs = layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs();
        assertEquals(2, glyphs.size());
        assertEquals(properties.getStandardCellSize(), glyphs.get(0).getSlotWidth());
        assertEquals(properties.getStandardCellSize(), glyphs.get(0).getSlotHeight());
        assertEquals(properties.getMarginLeft() + properties.getStandardCellSize(), glyphs.get(1).getSlotX());
        glyphs.forEach(this::assertDrawWithinSlot);
        glyphs.forEach(this::assertLegacyDrawCompatibility);
    }

    @Test
    void shouldGenerateCompactSlotAndDrawBoundsFromLayoutEngineGlyphs() throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(
                glyph("你", 120, 300),
                glyph("好", 260, 300)
        );
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);

        GenerateRequest request = request("你好", CopybookStyle.COMPACT, OutputFormat.PNG);
        LayoutPlan layoutPlan = layoutService.plan(request, dictionaryService.scan(request));

        List<PlacedGlyph> glyphs = layoutPlan.getPages().get(0).getLines().get(0).getPlacedGlyphs();
        assertEquals(2, glyphs.size());
        assertEquals(properties.getCompactTargetGlyphHeight(), glyphs.get(0).getDrawHeight());
        assertTrue(glyphs.get(0).getSlotWidth() > glyphs.get(0).getDrawWidth());
        assertEquals(properties.getMarginLeft() + glyphs.get(0).getSlotWidth() + properties.getCompactGlyphSpacing(),
                glyphs.get(1).getSlotX());
        glyphs.forEach(this::assertDrawWithinSlot);
        glyphs.forEach(this::assertLegacyDrawCompatibility);
    }

    private TestServices createServices(TestGlyph... glyphs) throws IOException {
        CopybookProperties properties = createPropertiesWithGlyphs(glyphs);
        TaskStorageService taskStorageService = new FileSystemTaskStorageService(properties);
        FileSystemDictionaryService dictionaryService = createDictionaryService(properties);
        PlaceholderLayoutService layoutService = new PlaceholderLayoutService(properties);
        FileSystemRenderService renderService = new FileSystemRenderService(
                new CopybookPageImageRenderer(properties),
                taskStorageService
        );
        FileSystemExportService exportService = new FileSystemExportService(taskStorageService);
        CopybookGenerationServiceImpl generationService = new CopybookGenerationServiceImpl(
                dictionaryService,
                layoutService,
                renderService,
                exportService,
                taskStorageService
        );
        return new TestServices(properties, taskStorageService, generationService);
    }

    private CopybookProperties createPropertiesWithGlyphs(TestGlyph... glyphs) throws IOException {
        Path resourceRoot = Files.createDirectories(tempDir.resolve("resource"));
        Path standardDir = Files.createDirectories(resourceRoot.resolve("transparent_chars"));
        Path compactDir = Files.createDirectories(resourceRoot.resolve("dynamic_width_chars_30"));
        Path layoutEngineDir = Files.createDirectories(resourceRoot.resolve("layout_engine_chars"));

        for (TestGlyph glyph : glyphs) {
            Path targetDir = glyph.compact ? compactDir : standardDir;
            writeGlyph(targetDir.resolve(glyph.character + ".png"), glyph.width, glyph.height);
            writeGlyph(layoutEngineDir.resolve(glyph.character + ".png"), glyph.width, glyph.height);
        }

        CopybookProperties properties = new CopybookProperties();
        properties.setResourceRoot(resourceRoot);
        properties.setGeneratedRoot(tempDir.resolve("generated"));
        properties.setFallbackCacheDir(tempDir.resolve("generated").resolve("fallback-cache"));
        properties.setUseLayoutEngine(true);
        return properties;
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

    private FileSystemDictionaryService createDictionaryService(CopybookProperties properties) {
        return new FileSystemDictionaryService(properties, new Java2dFontFallbackGlyphSource(properties));
    }

    private GenerateRequest request(String text, CopybookStyle style, OutputFormat outputFormat) {
        return request(text, style, outputFormat, PracticeMode.TRACE);
    }

    private GenerateRequest request(String text, CopybookStyle style, OutputFormat outputFormat, PracticeMode practiceMode) {
        GenerateRequest request = new GenerateRequest();
        request.setText(text);
        request.setStyle(style);
        request.setOutputFormat(outputFormat);
        request.setPracticeMode(practiceMode);
        return request;
    }

    private TestGlyph glyph(String character, int width, int height) {
        return new TestGlyph(character, width, height, false);
    }

    private TestGlyph compactGlyph(String character, int width, int height) {
        return new TestGlyph(character, width, height, true);
    }

    private void assertDrawWithinSlot(PlacedGlyph glyph) {
        assertTrue(glyph.getSlotWidth() > 0);
        assertTrue(glyph.getSlotHeight() > 0);
        assertTrue(glyph.getDrawWidth() > 0);
        assertTrue(glyph.getDrawHeight() > 0);
        assertTrue(glyph.getDrawX() >= glyph.getSlotX());
        assertTrue(glyph.getDrawY() >= glyph.getSlotY());
        assertTrue(glyph.getDrawX() + glyph.getDrawWidth() <= glyph.getSlotX() + glyph.getSlotWidth());
        assertTrue(glyph.getDrawY() + glyph.getDrawHeight() <= glyph.getSlotY() + glyph.getSlotHeight());
    }

    private void assertLegacyDrawCompatibility(PlacedGlyph glyph) {
        assertEquals(glyph.getDrawX(), glyph.getX());
        assertEquals(glyph.getDrawY(), glyph.getY());
        assertEquals(glyph.getDrawWidth(), glyph.getWidth());
        assertEquals(glyph.getDrawHeight(), glyph.getHeight());
    }

    private boolean imagesMatchInGlyphArea(BufferedImage left, BufferedImage right, List<PlacedGlyph> glyphs) {
        for (PlacedGlyph glyph : glyphs) {
            for (int x = glyph.getDrawX(); x < glyph.getDrawX() + glyph.getDrawWidth(); x++) {
                for (int y = glyph.getDrawY(); y < glyph.getDrawY() + glyph.getDrawHeight(); y++) {
                    if (left.getRGB(x, y) != right.getRGB(x, y)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private double averageDarkness(BufferedImage image, List<PlacedGlyph> glyphs) {
        long sampleCount = 0L;
        long totalDarkness = 0L;
        for (PlacedGlyph glyph : glyphs) {
            for (int x = glyph.getDrawX(); x < glyph.getDrawX() + glyph.getDrawWidth(); x++) {
                for (int y = glyph.getDrawY(); y < glyph.getDrawY() + glyph.getDrawHeight(); y++) {
                    Color color = new Color(image.getRGB(x, y));
                    int brightness = (color.getRed() + color.getGreen() + color.getBlue()) / 3;
                    totalDarkness += 255 - brightness;
                    sampleCount++;
                }
            }
        }
        return sampleCount == 0L ? 0.0d : (double) totalDarkness / sampleCount;
    }

    private record TestGlyph(String character, int width, int height, boolean compact) {
    }

    private record TestServices(
            CopybookProperties properties,
            TaskStorageService taskStorageService,
            CopybookGenerationServiceImpl generationService
    ) {
    }
}
