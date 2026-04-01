package com.fuchen.copybookgenerator.service.layout;

import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@DependsOnDatabaseInitialization
public class FontSizePresetBootstrap implements ApplicationRunner {

    private final FontSizePresetRepository repository;
    private final DefaultFontSizePresetCatalog defaultCatalog;

    public FontSizePresetBootstrap(FontSizePresetRepository repository) {
        this.repository = repository;
        this.defaultCatalog = new DefaultFontSizePresetCatalog();
    }

    @Override
    public void run(org.springframework.boot.ApplicationArguments args) {
        repository.ensureFontScheme(DefaultFontSizePresetCatalog.DEFAULT_FONT_SCHEME_KEY, "Default");
        long fontSchemeId = repository.findFontSchemeId(DefaultFontSizePresetCatalog.DEFAULT_FONT_SCHEME_KEY)
                .orElseThrow(() -> new IllegalStateException("Default font scheme was not initialized"));
        for (FontSizePresetDefinition definition : defaultCatalog.listDefaults()) {
            if (!repository.exists(fontSchemeId, definition.style(), definition.fontSizeLevel())) {
                repository.insertPreset(fontSchemeId, definition);
            }
        }
    }
}
