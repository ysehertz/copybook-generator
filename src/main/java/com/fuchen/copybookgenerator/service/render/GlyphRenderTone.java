package com.fuchen.copybookgenerator.service.render;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.PracticeMode;

public class GlyphRenderTone {

    private final float alpha;

    private GlyphRenderTone(float alpha) {
        this.alpha = alpha;
    }

    public static GlyphRenderTone from(PracticeMode practiceMode, CopybookProperties properties) {
        PracticeMode resolvedMode = practiceMode == null ? PracticeMode.TRACE : practiceMode;
        float resolvedAlpha = switch (resolvedMode) {
            case TRACE -> properties.getTraceAlpha();
            case COPY -> properties.getCopyAlpha();
        };
        return new GlyphRenderTone(resolvedAlpha);
    }

    public float getAlpha() {
        return alpha;
    }
}
