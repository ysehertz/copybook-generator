package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.model.FontSizeLevel;
import java.util.List;

public interface FontSizePresetLookup {

    RequestFontSizeLayoutParams resolve(String fontSchemeKey, FontSizeLevel fontSizeLevel);

    List<RequestFontSizeLayoutParams> findAll(String fontSchemeKey);
}
