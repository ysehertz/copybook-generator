package com.fuchen.copybookgenerator.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GlyphResource;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.OutputFormat;
import com.fuchen.copybookgenerator.model.ParsedLine;
import com.fuchen.copybookgenerator.model.ParsedText;
import com.fuchen.copybookgenerator.model.PracticeMode;
import com.fuchen.copybookgenerator.service.layout.LayoutService;
import com.fuchen.copybookgenerator.service.layout.RequestFontSizeLayoutParamsResolver;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class FontSizePresetPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RequestFontSizeLayoutParamsResolver requestFontSizeLayoutParamsResolver;

    @Autowired
    private LayoutService layoutService;

    @Test
    void shouldRenderBootstrappedDefaults() throws Exception {
        mockMvc.perform(get("/font-size-config"))
                .andExpect(status().isOk())
                .andExpect(view().name("font-size-config"))
                .andExpect(content().string(containsString("独立字号配置页")))
                .andExpect(content().string(containsString("格子尺寸")))
                .andExpect(content().string(containsString("真实预览")))
                .andExpect(content().string(containsString("刷新真实预览")))
                .andExpect(content().string(containsString("等待真实预览")))
                .andExpect(content().string(containsString("value=\"154\"")))
                .andExpect(content().string(containsString("value=\"0.14\"")))
                .andExpect(content().string(containsString("value=\"190\"")))
                .andExpect(content().string(containsString("value=\"0.035\"")));
    }

    @Test
    void shouldGenerateRealPreviewWithoutPersistingPresetChanges() throws Exception {
        double beforePaddingRatio = requestFontSizeLayoutParamsResolver
                .resolve(CopybookStyle.STANDARD, FontSizeLevel.SMALL)
                .standardPreset()
                .paddingRatio();

        mockMvc.perform(post("/font-size-config/preview")
                        .param("previewText", "你你你你你你你你你你你你你你你你你你你你你你你你你你你你你你")
                        .param("previewPracticeMode", "TRACE")
                        .param("standardPresets[0].fontSizeLevel", "SMALL")
                        .param("standardPresets[0].cellSize", "320")
                        .param("standardPresets[0].paddingRatio", "0.07")
                        .param("standardPresets[1].fontSizeLevel", "MEDIUM")
                        .param("standardPresets[1].cellSize", "180")
                        .param("standardPresets[1].paddingRatio", "0.14")
                        .param("standardPresets[2].fontSizeLevel", "LARGE")
                        .param("standardPresets[2].cellSize", "206")
                        .param("standardPresets[2].paddingRatio", "0.13")
                        .param("compactPresets[0].fontSizeLevel", "SMALL")
                        .param("compactPresets[0].glyphHeight", "165")
                        .param("compactPresets[0].targetGlyphHeight", "130")
                        .param("compactPresets[0].lineSpacing", "14")
                        .param("compactPresets[0].glyphSpacing", "8")
                        .param("compactPresets[0].latinInnerSpacingAdjust", "-5")
                        .param("compactPresets[0].verticalAlignOffsetRatio", "0.03")
                        .param("compactPresets[1].fontSizeLevel", "MEDIUM")
                        .param("compactPresets[1].glyphHeight", "280")
                        .param("compactPresets[1].targetGlyphHeight", "220")
                        .param("compactPresets[1].lineSpacing", "35")
                        .param("compactPresets[1].glyphSpacing", "16")
                        .param("compactPresets[1].latinInnerSpacingAdjust", "-5")
                        .param("compactPresets[1].verticalAlignOffsetRatio", "0.08")
                        .param("compactPresets[2].fontSizeLevel", "LARGE")
                        .param("compactPresets[2].glyphHeight", "215")
                        .param("compactPresets[2].targetGlyphHeight", "170")
                        .param("compactPresets[2].lineSpacing", "23")
                        .param("compactPresets[2].glyphSpacing", "12")
                        .param("compactPresets[2].latinInnerSpacingAdjust", "-5")
                        .param("compactPresets[2].verticalAlignOffsetRatio", "0.04"))
                .andExpect(status().isOk())
                .andExpect(view().name("font-size-config"))
                .andExpect(content().string(containsString("真实预览已刷新")))
                .andExpect(content().string(containsString("/generated/preview/")))
                .andExpect(content().string(containsString("STANDARD 真实预览")))
                .andExpect(content().string(containsString("COMPACT 真实预览")));

        double afterPaddingRatio = requestFontSizeLayoutParamsResolver
                .resolve(CopybookStyle.STANDARD, FontSizeLevel.SMALL)
                .standardPreset()
                .paddingRatio();

        assertEquals(beforePaddingRatio, afterPaddingRatio);
    }

    @Test
    void shouldPersistUpdatedPresetsAndAffectLayoutChain() throws Exception {
        mockMvc.perform(post("/font-size-config")
                        .param("standardPresets[0].fontSizeLevel", "SMALL")
                        .param("standardPresets[0].cellSize", "140")
                        .param("standardPresets[0].paddingRatio", "0.11")
                        .param("standardPresets[1].fontSizeLevel", "MEDIUM")
                        .param("standardPresets[1].cellSize", "181")
                        .param("standardPresets[1].paddingRatio", "0.14")
                        .param("standardPresets[2].fontSizeLevel", "LARGE")
                        .param("standardPresets[2].cellSize", "206")
                        .param("standardPresets[2].paddingRatio", "0.13")
                        .param("compactPresets[0].fontSizeLevel", "SMALL")
                        .param("compactPresets[0].glyphHeight", "166")
                        .param("compactPresets[0].targetGlyphHeight", "130")
                        .param("compactPresets[0].lineSpacing", "14")
                        .param("compactPresets[0].glyphSpacing", "8")
                        .param("compactPresets[0].latinInnerSpacingAdjust", "-5")
                        .param("compactPresets[0].verticalAlignOffsetRatio", "0.03")
                        .param("compactPresets[1].fontSizeLevel", "MEDIUM")
                        .param("compactPresets[1].glyphHeight", "210")
                        .param("compactPresets[1].targetGlyphHeight", "158")
                        .param("compactPresets[1].lineSpacing", "22")
                        .param("compactPresets[1].glyphSpacing", "13")
                        .param("compactPresets[1].latinInnerSpacingAdjust", "-4")
                        .param("compactPresets[1].verticalAlignOffsetRatio", "0.05")
                        .param("compactPresets[2].fontSizeLevel", "LARGE")
                        .param("compactPresets[2].glyphHeight", "215")
                        .param("compactPresets[2].targetGlyphHeight", "170")
                        .param("compactPresets[2].lineSpacing", "23")
                        .param("compactPresets[2].glyphSpacing", "12")
                        .param("compactPresets[2].latinInnerSpacingAdjust", "-5")
                        .param("compactPresets[2].verticalAlignOffsetRatio", "0.04"))
                .andExpect(status().isOk())
                .andExpect(view().name("font-size-config"))
                .andExpect(content().string(containsString("保存成功")));

        var smallStandard = requestFontSizeLayoutParamsResolver.resolve(CopybookStyle.STANDARD, FontSizeLevel.SMALL);
        var mediumCompact = requestFontSizeLayoutParamsResolver.resolve(CopybookStyle.COMPACT, FontSizeLevel.MEDIUM);

        assertEquals(140, smallStandard.standardPreset().cellSize());
        assertEquals(0.11d, smallStandard.standardPreset().paddingRatio());
        assertEquals(210, mediumCompact.compactPreset().glyphHeight());
        assertEquals(158, mediumCompact.compactPreset().targetGlyphHeight());
        assertEquals(22, mediumCompact.compactPreset().lineSpacing());
        assertEquals(13, mediumCompact.compactPreset().glyphSpacing());

        LayoutPlan standardLayout = layoutService.plan(request(CopybookStyle.STANDARD, FontSizeLevel.SMALL), scanResult(CopybookStyle.STANDARD));
        assertEquals(140, standardLayout.getPages().get(0).getLines().get(0).getPlacedGlyphs().get(0).getSlotWidth());

        LayoutPlan compactLayout = layoutService.plan(request(CopybookStyle.COMPACT, FontSizeLevel.MEDIUM), scanResult(CopybookStyle.COMPACT));
        assertEquals(210, compactLayout.getPages().get(0).getLines().get(0).getHeight());
    }

    @Test
    void shouldRejectOutOfRangeValuesWithoutPersisting() throws Exception {
        double beforePaddingRatio = requestFontSizeLayoutParamsResolver
                .resolve(CopybookStyle.STANDARD, FontSizeLevel.MEDIUM)
                .standardPreset()
                .paddingRatio();

        mockMvc.perform(post("/font-size-config")
                        .param("standardPresets[0].fontSizeLevel", "SMALL")
                        .param("standardPresets[0].cellSize", "154")
                        .param("standardPresets[0].paddingRatio", "0.15")
                        .param("standardPresets[1].fontSizeLevel", "MEDIUM")
                        .param("standardPresets[1].cellSize", "180")
                        .param("standardPresets[1].paddingRatio", "0.99")
                        .param("standardPresets[2].fontSizeLevel", "LARGE")
                        .param("standardPresets[2].cellSize", "206")
                        .param("standardPresets[2].paddingRatio", "0.13")
                        .param("compactPresets[0].fontSizeLevel", "SMALL")
                        .param("compactPresets[0].glyphHeight", "165")
                        .param("compactPresets[0].targetGlyphHeight", "130")
                        .param("compactPresets[0].lineSpacing", "14")
                        .param("compactPresets[0].glyphSpacing", "8")
                        .param("compactPresets[0].latinInnerSpacingAdjust", "-5")
                        .param("compactPresets[0].verticalAlignOffsetRatio", "0.03")
                        .param("compactPresets[1].fontSizeLevel", "MEDIUM")
                        .param("compactPresets[1].glyphHeight", "190")
                        .param("compactPresets[1].targetGlyphHeight", "150")
                        .param("compactPresets[1].lineSpacing", "18")
                        .param("compactPresets[1].glyphSpacing", "10")
                        .param("compactPresets[1].latinInnerSpacingAdjust", "-5")
                        .param("compactPresets[1].verticalAlignOffsetRatio", "0.035")
                        .param("compactPresets[2].fontSizeLevel", "LARGE")
                        .param("compactPresets[2].glyphHeight", "215")
                        .param("compactPresets[2].targetGlyphHeight", "170")
                        .param("compactPresets[2].lineSpacing", "23")
                        .param("compactPresets[2].glyphSpacing", "12")
                        .param("compactPresets[2].latinInnerSpacingAdjust", "-5")
                        .param("compactPresets[2].verticalAlignOffsetRatio", "0.04"))
                .andExpect(status().isOk())
                .andExpect(view().name("font-size-config"))
                .andExpect(content().string(containsString("paddingRatio 不能大于 0.40")));

        double afterPaddingRatio = requestFontSizeLayoutParamsResolver
                .resolve(CopybookStyle.STANDARD, FontSizeLevel.MEDIUM)
                .standardPreset()
                .paddingRatio();

        assertEquals(beforePaddingRatio, afterPaddingRatio);
    }

    private GenerateRequest request(CopybookStyle style, FontSizeLevel level) {
        GenerateRequest request = new GenerateRequest();
        request.setText("你");
        request.setStyle(style);
        request.setFontSizeLevel(level);
        request.setOutputFormat(OutputFormat.PNG);
        request.setPracticeMode(PracticeMode.TRACE);
        return request;
    }

    private DictionaryScanResult scanResult(CopybookStyle style) {
        GlyphResource glyph = new GlyphResource();
        glyph.setCharacter("你");
        glyph.setWidth(180);
        glyph.setHeight(300);
        glyph.setStyle(style);

        ParsedLine line = new ParsedLine();
        line.setLineNumber(1);
        line.setGlyphs(List.of(glyph));

        ParsedText parsedText = new ParsedText();
        parsedText.setStyle(style);
        parsedText.setLines(List.of(line));

        DictionaryScanResult result = new DictionaryScanResult();
        result.setRenderableChars(List.of("你"));
        result.setRenderableGlyphs(List.of(glyph));
        result.setParsedText(parsedText);
        return result;
    }
}
