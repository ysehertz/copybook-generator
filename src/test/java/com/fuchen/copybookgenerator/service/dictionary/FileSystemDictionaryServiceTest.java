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
        FileSystemDictionaryService service = new FileSystemDictionaryService(properties);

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
        FileSystemDictionaryService service = new FileSystemDictionaryService(properties);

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
        FileSystemDictionaryService service = new FileSystemDictionaryService(properties);

        DictionaryScanResult result = service.scan(request("你A你B"));

        assertIterableEquals(java.util.List.of("你", "你"), result.getRenderableChars());
        assertIterableEquals(java.util.List.of("A", "B"), result.getMissingChars());
        assertEquals(2, result.getSkippedCharCount());
        assertEquals(2, result.getRenderableGlyphs().size());
        assertFalse(result.getRenderableGlyphs().isEmpty());
        assertEquals(300, result.getRenderableGlyphs().get(0).getHeight());
    }

    private CopybookProperties createProperties(boolean useLayoutEngine) throws IOException {
        Path resourceRoot = Files.createDirectories(tempDir.resolve("resource"));
        Files.createDirectories(resourceRoot.resolve("transparent_chars"));
        Files.createDirectories(resourceRoot.resolve("dynamic_width_chars_30"));
        Files.createDirectories(resourceRoot.resolve("layout_engine_chars"));

        CopybookProperties properties = new CopybookProperties();
        properties.setResourceRoot(resourceRoot);
        properties.setGeneratedRoot(tempDir.resolve("generated"));
        properties.setUseLayoutEngine(useLayoutEngine);
        return properties;
    }

    private GenerateRequest request(String text) {
        GenerateRequest request = new GenerateRequest();
        request.setText(text);
        request.setStyle(CopybookStyle.STANDARD);
        request.setOutputFormat(OutputFormat.PNG);
        return request;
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
