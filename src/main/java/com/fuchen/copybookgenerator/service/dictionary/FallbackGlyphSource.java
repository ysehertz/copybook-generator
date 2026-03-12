package com.fuchen.copybookgenerator.service.dictionary;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.GlyphResource;
import java.util.Optional;

public interface FallbackGlyphSource {

    Optional<GlyphResource> findGlyph(String character, CopybookStyle style);
}
