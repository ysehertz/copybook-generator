package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import org.springframework.beans.factory.annotation.Autowired;
import com.fuchen.copybookgenerator.config.CopybookProperties;
import org.springframework.stereotype.Component;

@Component
public class RequestFontSizeLayoutParamsResolver {

    private final FontSizePresetLookup fontSizePresetLookup;
    private final String defaultFontSchemeKey;

    public RequestFontSizeLayoutParamsResolver() {
        this(new FontSizePresetLookup() {
            private final DefaultFontSizePresetCatalog defaultCatalog = new DefaultFontSizePresetCatalog();

            @Override
            public RequestFontSizeLayoutParams resolve(String fontSchemeKey, FontSizeLevel fontSizeLevel) {
                return defaultCatalog.resolve(fontSizeLevel);
            }

            @Override
            public java.util.List<RequestFontSizeLayoutParams> findAll(String fontSchemeKey) {
                return defaultCatalog.listAll();
            }
        }, DefaultFontSizePresetCatalog.DEFAULT_FONT_SCHEME_KEY);
    }

    @Autowired
    public RequestFontSizeLayoutParamsResolver(FontSizePresetLookup fontSizePresetLookup,
                                               CopybookProperties copybookProperties) {
        this(fontSizePresetLookup, copybookProperties.getDefaultFontSchemeKey());
    }

    RequestFontSizeLayoutParamsResolver(FontSizePresetLookup fontSizePresetLookup,
                                        String defaultFontSchemeKey) {
        this.fontSizePresetLookup = fontSizePresetLookup;
        this.defaultFontSchemeKey = defaultFontSchemeKey;
    }

    public RequestFontSizeLayoutParams resolve(CopybookStyle style, FontSizeLevel fontSizeLevel) {
        CopybookStyle resolvedStyle = style == null ? CopybookStyle.STANDARD : style;
        RequestFontSizeLayoutParams resolvedParams = fontSizePresetLookup.resolve(defaultFontSchemeKey, fontSizeLevel);
        return new RequestFontSizeLayoutParams(
                resolvedStyle,
                resolvedParams.fontSizeLevel(),
                resolvedParams.standardPreset(),
                resolvedParams.compactPreset()
        );
    }
}
