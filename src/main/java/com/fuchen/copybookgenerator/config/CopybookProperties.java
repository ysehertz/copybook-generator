package com.fuchen.copybookgenerator.config;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "copybook")
public class CopybookProperties {

    private Path resourceRoot = Path.of("resource");
    private String standardDir = "transparent_chars";
    private String compactDir = "dynamic_width_chars_30";
    private String layoutEngineDir = "layout_engine_chars";
    private boolean useLayoutEngine = true;
    private int pageWidth = 2480;
    private int pageHeight = 3508;
    private int marginTop = 160;
    private int marginRight = 160;
    private int marginBottom = 160;
    private int marginLeft = 160;
    private int standardCellSize = 350;
    private int compactGlyphHeight = 350;
    private int compactGlyphSpacing = 20;
    private int compactLineSpacing = 40;
    private double standardPaddingRatio = 0.12d;
    private double compactPaddingRatio = 0.04d;
    private int compactTargetGlyphHeight = 300;
    private float traceAlpha = 1.0f;
    private float copyAlpha = 0.36f;
    private Path generatedRoot = Path.of("generated");
    private Path fontSizeDbPath = Path.of("generated", "font-size-config", "copybook");
    private String defaultFontSchemeKey = "default";
    private boolean fallbackEnabled = true;
    private java.util.List<String> fallbackFontFamilies = new java.util.ArrayList<>(java.util.List.of(
            "Microsoft YaHei UI",
            "Segoe UI",
            "Arial",
            "PingFang SC",
            "Helvetica Neue",
            "Noto Sans CJK SC",
            "Noto Sans",
            "DejaVu Sans",
            "SansSerif"
    ));
    private Path fallbackCacheDir = Path.of("generated", "fallback-cache");
    private int fallbackCanvasHeight = 300;
    private double fallbackHorizontalPaddingRatio = 0.08d;
    private double fallbackBaselineRatio = 0.78d;
    private boolean fallbackAntialias = true;

    public Path getResourceRoot() {
        return resourceRoot;
    }

    public void setResourceRoot(Path resourceRoot) {
        this.resourceRoot = resourceRoot;
    }

    public String getStandardDir() {
        return standardDir;
    }

    public void setStandardDir(String standardDir) {
        this.standardDir = standardDir;
    }

    public String getCompactDir() {
        return compactDir;
    }

    public void setCompactDir(String compactDir) {
        this.compactDir = compactDir;
    }

    public String getLayoutEngineDir() {
        return layoutEngineDir;
    }

    public void setLayoutEngineDir(String layoutEngineDir) {
        this.layoutEngineDir = layoutEngineDir;
    }

    public boolean isUseLayoutEngine() {
        return useLayoutEngine;
    }

    public void setUseLayoutEngine(boolean useLayoutEngine) {
        this.useLayoutEngine = useLayoutEngine;
    }

    public int getPageWidth() {
        return pageWidth;
    }

    public void setPageWidth(int pageWidth) {
        this.pageWidth = pageWidth;
    }

    public int getPageHeight() {
        return pageHeight;
    }

    public void setPageHeight(int pageHeight) {
        this.pageHeight = pageHeight;
    }

    public int getMarginTop() {
        return marginTop;
    }

    public void setMarginTop(int marginTop) {
        this.marginTop = marginTop;
    }

    public int getMarginRight() {
        return marginRight;
    }

    public void setMarginRight(int marginRight) {
        this.marginRight = marginRight;
    }

    public int getMarginBottom() {
        return marginBottom;
    }

    public void setMarginBottom(int marginBottom) {
        this.marginBottom = marginBottom;
    }

    public int getMarginLeft() {
        return marginLeft;
    }

    public void setMarginLeft(int marginLeft) {
        this.marginLeft = marginLeft;
    }

    public int getStandardCellSize() {
        return standardCellSize;
    }

    public void setStandardCellSize(int standardCellSize) {
        this.standardCellSize = standardCellSize;
    }

    public int getCompactGlyphHeight() {
        return compactGlyphHeight;
    }

    public void setCompactGlyphHeight(int compactGlyphHeight) {
        this.compactGlyphHeight = compactGlyphHeight;
    }

    public int getCompactGlyphSpacing() {
        return compactGlyphSpacing;
    }

    public void setCompactGlyphSpacing(int compactGlyphSpacing) {
        this.compactGlyphSpacing = compactGlyphSpacing;
    }

    public int getCompactLineSpacing() {
        return compactLineSpacing;
    }

    public void setCompactLineSpacing(int compactLineSpacing) {
        this.compactLineSpacing = compactLineSpacing;
    }

    public double getStandardPaddingRatio() {
        return standardPaddingRatio;
    }

    public void setStandardPaddingRatio(double standardPaddingRatio) {
        this.standardPaddingRatio = standardPaddingRatio;
    }

    public double getCompactPaddingRatio() {
        return compactPaddingRatio;
    }

    public void setCompactPaddingRatio(double compactPaddingRatio) {
        this.compactPaddingRatio = compactPaddingRatio;
    }

    public int getCompactTargetGlyphHeight() {
        return compactTargetGlyphHeight;
    }

    public void setCompactTargetGlyphHeight(int compactTargetGlyphHeight) {
        this.compactTargetGlyphHeight = compactTargetGlyphHeight;
    }

    public float getTraceAlpha() {
        return traceAlpha;
    }

    public void setTraceAlpha(float traceAlpha) {
        this.traceAlpha = traceAlpha;
    }

    public float getCopyAlpha() {
        return copyAlpha;
    }

    public void setCopyAlpha(float copyAlpha) {
        this.copyAlpha = copyAlpha;
    }

    public Path getGeneratedRoot() {
        return generatedRoot;
    }

    public void setGeneratedRoot(Path generatedRoot) {
        this.generatedRoot = generatedRoot;
    }

    public Path getFontSizeDbPath() {
        return fontSizeDbPath;
    }

    public void setFontSizeDbPath(Path fontSizeDbPath) {
        this.fontSizeDbPath = fontSizeDbPath;
    }

    public String getDefaultFontSchemeKey() {
        return defaultFontSchemeKey;
    }

    public void setDefaultFontSchemeKey(String defaultFontSchemeKey) {
        this.defaultFontSchemeKey = defaultFontSchemeKey;
    }

    public boolean isFallbackEnabled() {
        return fallbackEnabled;
    }

    public void setFallbackEnabled(boolean fallbackEnabled) {
        this.fallbackEnabled = fallbackEnabled;
    }

    public java.util.List<String> getFallbackFontFamilies() {
        return fallbackFontFamilies;
    }

    public void setFallbackFontFamilies(java.util.List<String> fallbackFontFamilies) {
        this.fallbackFontFamilies = fallbackFontFamilies;
    }

    public Path getFallbackCacheDir() {
        return fallbackCacheDir;
    }

    public void setFallbackCacheDir(Path fallbackCacheDir) {
        this.fallbackCacheDir = fallbackCacheDir;
    }

    public int getFallbackCanvasHeight() {
        return fallbackCanvasHeight;
    }

    public void setFallbackCanvasHeight(int fallbackCanvasHeight) {
        this.fallbackCanvasHeight = fallbackCanvasHeight;
    }

    public double getFallbackHorizontalPaddingRatio() {
        return fallbackHorizontalPaddingRatio;
    }

    public void setFallbackHorizontalPaddingRatio(double fallbackHorizontalPaddingRatio) {
        this.fallbackHorizontalPaddingRatio = fallbackHorizontalPaddingRatio;
    }

    public double getFallbackBaselineRatio() {
        return fallbackBaselineRatio;
    }

    public void setFallbackBaselineRatio(double fallbackBaselineRatio) {
        this.fallbackBaselineRatio = fallbackBaselineRatio;
    }

    public boolean isFallbackAntialias() {
        return fallbackAntialias;
    }

    public void setFallbackAntialias(boolean fallbackAntialias) {
        this.fallbackAntialias = fallbackAntialias;
    }

    public Path resolveGlyphDirectory(CopybookStyle style) {
        if (useLayoutEngine) {
            return resourceRoot.resolve(layoutEngineDir);
        }
        return resolveLegacyGlyphDirectory(style);
    }

    public Path resolveLegacyGlyphDirectory(CopybookStyle style) {
        return switch (style) {
            case STANDARD -> resourceRoot.resolve(standardDir);
            case COMPACT -> resourceRoot.resolve(compactDir);
        };
    }

    public Path resolveStyleDirectory(CopybookStyle style) {
        return resolveGlyphDirectory(style);
    }

    public Path resolveFallbackCacheDirectory() {
        return fallbackCacheDir;
    }

    public int getContentWidth() {
        return Math.max(1, pageWidth - marginLeft - marginRight);
    }

    public int getContentHeight() {
        return Math.max(1, pageHeight - marginTop - marginBottom);
    }
}
