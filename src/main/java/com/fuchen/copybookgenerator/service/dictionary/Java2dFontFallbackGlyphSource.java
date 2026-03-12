package com.fuchen.copybookgenerator.service.dictionary;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.GlyphResource;
import com.fuchen.copybookgenerator.model.GlyphSourceType;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Service;

@Service
public class Java2dFontFallbackGlyphSource implements FallbackGlyphSource {

    private static final String CACHE_SCHEMA_VERSION = "v1_6_fallback";
    private static final Set<Integer> SUPPORTED_CODE_POINTS = buildSupportedCodePoints();

    private final CopybookProperties copybookProperties;
    private final ConcurrentMap<String, GeneratedGlyph> glyphCache = new ConcurrentHashMap<>();
    private final Map<String, String> availableFontFamilies;

    public Java2dFontFallbackGlyphSource(CopybookProperties copybookProperties) {
        this.copybookProperties = copybookProperties;
        this.availableFontFamilies = loadAvailableFontFamilies();
    }

    @Override
    public Optional<GlyphResource> findGlyph(String character, CopybookStyle style) {
        if (!copybookProperties.isFallbackEnabled() || character == null || character.isEmpty()) {
            return Optional.empty();
        }

        int codePoint = character.codePointAt(0);
        if (!isSupportedCharacter(codePoint)) {
            return Optional.empty();
        }

        Optional<Font> font = resolveFont(codePoint);
        if (font.isEmpty()) {
            return Optional.empty();
        }

        GeneratedGlyph generatedGlyph = glyphCache.computeIfAbsent(cacheKey(character, font.get()), key -> generateGlyph(character, font.get()));
        GlyphResource glyphResource = new GlyphResource();
        glyphResource.setCharacter(character);
        glyphResource.setImagePath(generatedGlyph.imagePath().toString());
        glyphResource.setWidth(generatedGlyph.width());
        glyphResource.setHeight(generatedGlyph.height());
        glyphResource.setStyle(style);
        glyphResource.setSourceType(GlyphSourceType.FALLBACK);
        return Optional.of(glyphResource);
    }

    private GeneratedGlyph generateGlyph(String character, Font font) {
        int canvasHeight = Math.max(1, copybookProperties.getFallbackCanvasHeight());
        int padding = Math.max(1, (int) Math.round(copybookProperties.getFallbackHorizontalPaddingRatio() * canvasHeight));
        float baseline = (float) (copybookProperties.getFallbackBaselineRatio() * canvasHeight);
        Font derivedFont = font.deriveFont(Font.PLAIN, canvasHeight * 0.72f);
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D probeGraphics = probe.createGraphics();
        try {
            applyRenderingHints(probeGraphics);
            GlyphVector glyphVector = derivedFont.createGlyphVector(probeGraphics.getFontRenderContext(), character);
            Rectangle2D bounds = glyphVector.getOutline(0f, baseline).getBounds2D();
            int width = Math.max(1, (int) Math.ceil(bounds.getWidth()) + (padding * 2));
            Path imagePath = copybookProperties.resolveFallbackCacheDirectory().toAbsolutePath().normalize()
                    .resolve(hashKey(character, font) + ".png");
            writeGlyphImageIfMissing(imagePath, width, canvasHeight, glyphVector, bounds, padding, baseline);
            return new GeneratedGlyph(imagePath, width, canvasHeight);
        } finally {
            probeGraphics.dispose();
        }
    }

    private void writeGlyphImageIfMissing(
            Path imagePath,
            int width,
            int canvasHeight,
            GlyphVector glyphVector,
            Rectangle2D bounds,
            int padding,
            float baseline
    ) {
        if (Files.isRegularFile(imagePath)) {
            return;
        }

        try {
            Files.createDirectories(imagePath.getParent());
            BufferedImage image = new BufferedImage(width, canvasHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                applyRenderingHints(graphics);
                graphics.setColor(Color.BLACK);
                float drawX = (float) (padding - bounds.getX());
                graphics.fill(glyphVector.getOutline(drawX, baseline));
            } finally {
                graphics.dispose();
            }
            ImageIO.write(image, "png", imagePath.toFile());
        } catch (IOException ex) {
            throw new UncheckedIOException("生成 fallback 字形失败: " + imagePath, ex);
        }
    }

    private void applyRenderingHints(Graphics2D graphics) {
        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                copybookProperties.isFallbackAntialias() ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF
        );
        graphics.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                copybookProperties.isFallbackAntialias()
                        ? RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                        : RenderingHints.VALUE_TEXT_ANTIALIAS_OFF
        );
        graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private Optional<Font> resolveFont(int codePoint) {
        List<String> fontFamilies = copybookProperties.getFallbackFontFamilies();
        if (fontFamilies != null) {
            for (String family : fontFamilies) {
                if (family == null || family.isBlank()) {
                    continue;
                }
                String resolvedFamily = availableFontFamilies.get(normalizeFamilyName(family));
                if (resolvedFamily == null) {
                    continue;
                }
                Font font = new Font(resolvedFamily, Font.PLAIN, copybookProperties.getFallbackCanvasHeight());
                if (font.canDisplay(codePoint)) {
                    return Optional.of(font);
                }
            }
        }

        Font logicalFont = new Font("SansSerif", Font.PLAIN, copybookProperties.getFallbackCanvasHeight());
        return logicalFont.canDisplay(codePoint) ? Optional.of(logicalFont) : Optional.empty();
    }

    private String cacheKey(String character, Font font) {
        return character
                + "|" + font.getFontName(Locale.ROOT)
                + "|" + Math.max(1, copybookProperties.getFallbackCanvasHeight())
                + "|" + copybookProperties.getFallbackHorizontalPaddingRatio()
                + "|" + copybookProperties.getFallbackBaselineRatio()
                + "|" + copybookProperties.isFallbackAntialias()
                + "|" + CACHE_SCHEMA_VERSION;
    }

    private String hashKey(String character, Font font) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(cacheKey(character, font).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 不可用", ex);
        }
    }

    private boolean isSupportedCharacter(int codePoint) {
        return SUPPORTED_CODE_POINTS.contains(codePoint);
    }

    private Map<String, String> loadAvailableFontFamilies() {
        Map<String, String> families = new ConcurrentHashMap<>();
        for (String family : java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames(Locale.ROOT)) {
            families.putIfAbsent(normalizeFamilyName(family), family);
        }
        return Map.copyOf(families);
    }

    private String normalizeFamilyName(String family) {
        return family.trim().toLowerCase(Locale.ROOT);
    }

    private static Set<Integer> buildSupportedCodePoints() {
        Set<Integer> codePoints = new LinkedHashSet<>();
        addRange(codePoints, 'A', 'Z');
        addRange(codePoints, 'a', 'z');
        addRange(codePoints, '0', '9');
        addCharacters(codePoints, ".,;:!?'\"()[]{}<>-_/\\@#%&*+=");
        addCharacters(codePoints, "，。！？；：、“”‘’（）《》【】—…·");
        return Set.copyOf(codePoints);
    }

    private static void addRange(Set<Integer> codePoints, char start, char end) {
        for (char value = start; value <= end; value++) {
            codePoints.add((int) value);
        }
    }

    private static void addCharacters(Set<Integer> codePoints, String characters) {
        characters.codePoints().forEach(codePoints::add);
    }

    private record GeneratedGlyph(Path imagePath, int width, int height) {
    }
}
