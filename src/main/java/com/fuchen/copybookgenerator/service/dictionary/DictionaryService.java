package com.fuchen.copybookgenerator.service.dictionary;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GlyphResource;
import java.util.Optional;

public interface DictionaryService {

    DictionaryScanResult scan(GenerateRequest request);

    Optional<GlyphResource> findGlyphResource(CopybookStyle style, String character);
}
