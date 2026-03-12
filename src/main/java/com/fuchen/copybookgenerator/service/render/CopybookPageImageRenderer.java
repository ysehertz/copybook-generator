package com.fuchen.copybookgenerator.service.render;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.LayoutLine;
import com.fuchen.copybookgenerator.model.LayoutPage;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.PlacedGlyph;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Component;

@Component
public class CopybookPageImageRenderer {

    private static final Color PAGE_BACKGROUND = Color.WHITE;
    private static final Color GRID_COLOR = new Color(145, 145, 145);
    private static final Color GRID_SECONDARY_COLOR = new Color(185, 185, 185);
    private static final Color GUIDE_LINE_COLOR = new Color(180, 180, 180);

    private final CopybookProperties copybookProperties;
    private final Map<Path, BufferedImage> glyphCache = new ConcurrentHashMap<>();

    public CopybookPageImageRenderer(CopybookProperties copybookProperties) {
        this.copybookProperties = copybookProperties;
    }

    public BufferedImage renderPage(GenerateRequest request, LayoutPlan layoutPlan, LayoutPage layoutPage) {
        BufferedImage canvas = new BufferedImage(
                layoutPlan.getPageWidth(),
                layoutPlan.getPageHeight(),
                BufferedImage.TYPE_INT_RGB
        );
        Graphics2D graphics = canvas.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setColor(PAGE_BACKGROUND);
            graphics.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

            if (layoutPlan.getStyle() == CopybookStyle.STANDARD) {
                renderStandardPage(graphics, request, layoutPage);
            } else {
                renderCompactPage(graphics, request, layoutPlan, layoutPage);
            }
            return canvas;
        } finally {
            graphics.dispose();
        }
    }

    private void renderStandardPage(Graphics2D graphics, GenerateRequest request, LayoutPage layoutPage) {
        Stroke defaultStroke = graphics.getStroke();
        for (LayoutLine line : layoutPage.getLines()) {
            for (PlacedGlyph glyph : line.getPlacedGlyphs()) {
                drawStandardCell(graphics, glyph);
                drawGlyph(graphics, request, glyph);
            }
        }
        graphics.setStroke(defaultStroke);
    }

    private void renderCompactPage(Graphics2D graphics, GenerateRequest request, LayoutPlan layoutPlan, LayoutPage layoutPage) {
        Stroke defaultStroke = graphics.getStroke();
        graphics.setColor(GUIDE_LINE_COLOR);
        graphics.setStroke(new BasicStroke(2f));
        for (LayoutLine line : layoutPage.getLines()) {
            int guideY = Math.min(
                    layoutPlan.getPageHeight() - 2,
                    line.getY() + line.getHeight() + Math.max(10, copybookProperties.getCompactLineSpacing() / 2)
            );
            graphics.drawLine(
                    layoutPlan.getContentX(),
                    guideY,
                    layoutPlan.getContentX() + layoutPlan.getContentWidth(),
                    guideY
            );
            for (PlacedGlyph glyph : line.getPlacedGlyphs()) {
                drawGlyph(graphics, request, glyph);
            }
        }
        graphics.setStroke(defaultStroke);
    }

    private void drawStandardCell(Graphics2D graphics, PlacedGlyph glyph) {
        int x = glyph.hasSlotBounds() ? glyph.getSlotX() : glyph.getX();
        int y = glyph.hasSlotBounds() ? glyph.getSlotY() : glyph.getY();
        int width = glyph.hasSlotBounds() ? glyph.getSlotWidth() : glyph.getWidth();
        int height = glyph.hasSlotBounds() ? glyph.getSlotHeight() : glyph.getHeight();
        int midX = x + (width / 2);
        int midY = y + (height / 2);

        graphics.setColor(GRID_COLOR);
        graphics.setStroke(new BasicStroke(2f));
        graphics.drawRect(x, y, width, height);
        graphics.drawLine(midX, y, midX, y + height);
        graphics.drawLine(x, midY, x + width, midY);

        graphics.setColor(GRID_SECONDARY_COLOR);
        graphics.setStroke(new BasicStroke(1f));
        graphics.drawLine(x, y, x + width, y + height);
        graphics.drawLine(x + width, y, x, y + height);
    }

    private void drawGlyph(Graphics2D graphics, GenerateRequest request, PlacedGlyph glyph) {
        BufferedImage glyphImage = loadGlyphImage(Path.of(glyph.getImagePath()));
        int targetX = glyph.getDrawX();
        int targetY = glyph.getDrawY();
        int targetWidth = Math.max(1, glyph.getDrawWidth());
        int targetHeight = Math.max(1, glyph.getDrawHeight());
        Composite defaultComposite = graphics.getComposite();
        try {
            float alpha = GlyphRenderTone.from(request.getPracticeMode(), copybookProperties).getAlpha();
            graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            graphics.drawImage(glyphImage, targetX, targetY, targetWidth, targetHeight, null);
        } finally {
            graphics.setComposite(defaultComposite);
        }
    }

    private BufferedImage loadGlyphImage(Path glyphPath) {
        Path normalizedPath = glyphPath.toAbsolutePath().normalize();
        return glyphCache.computeIfAbsent(normalizedPath, path -> {
            try {
                BufferedImage image = ImageIO.read(path.toFile());
                if (image == null) {
                    throw new GlyphRenderingException("无法读取字形图片: " + path);
                }
                return image;
            } catch (IOException ex) {
                throw new UncheckedIOException("读取字形图片失败: " + path, ex);
            }
        });
    }
}
