package com.fuchen.copybookgenerator.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.fuchen.copybookgenerator.model.CompactFontSizePresetForm;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import com.fuchen.copybookgenerator.model.FontSizePresetConfigForm;
import com.fuchen.copybookgenerator.model.StandardFontSizePresetForm;
import com.fuchen.copybookgenerator.service.layout.FontSizePresetAdminService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(FontSizePresetPageController.class)
class FontSizePresetPageTemplateRenderingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FontSizePresetAdminService fontSizePresetAdminService;

    @Test
    void shouldRenderFontSizeConfigPage() throws Exception {
        when(fontSizePresetAdminService.loadForm()).thenReturn(sampleForm());

        mockMvc.perform(get("/font-size-config"))
                .andExpect(status().isOk())
                .andExpect(view().name("font-size-config"))
                .andExpect(content().string(containsString("独立字号配置页")))
                .andExpect(content().string(containsString("STANDARD")))
                .andExpect(content().string(containsString("COMPACT")))
                .andExpect(content().string(containsString("格子尺寸")))
                .andExpect(content().string(containsString("格内留白比例")))
                .andExpect(content().string(containsString("字框高度")))
                .andExpect(content().string(containsString("目标字高")))
                .andExpect(content().string(containsString("实时预览")))
                .andExpect(content().string(containsString("STANDARD 预览")))
                .andExpect(content().string(containsString("COMPACT 预览")))
                .andExpect(content().string(containsString("data-preview-style=\"standard\"")))
                .andExpect(content().string(containsString("data-preview-style=\"compact\"")))
                .andExpect(content().string(containsString("保存字号参数")))
                .andExpect(content().string(containsString("154")))
                .andExpect(content().string(containsString("190")));
    }

    @Test
    void shouldRenderValidationFeedbackOnInvalidSubmit() throws Exception {
        when(fontSizePresetAdminService.loadForm()).thenReturn(sampleForm());

        mockMvc.perform(post("/font-size-config")
                        .param("standardPresets[0].fontSizeLevel", "SMALL")
                        .param("standardPresets[0].cellSize", "40")
                        .param("standardPresets[0].paddingRatio", "0.15")
                        .param("standardPresets[1].fontSizeLevel", "MEDIUM")
                        .param("standardPresets[1].cellSize", "180")
                        .param("standardPresets[1].paddingRatio", "0.14")
                        .param("standardPresets[2].fontSizeLevel", "LARGE")
                        .param("standardPresets[2].cellSize", "206")
                        .param("standardPresets[2].paddingRatio", "0.13")
                        .param("compactPresets[0].fontSizeLevel", "SMALL")
                        .param("compactPresets[0].glyphHeight", "")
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
                .andExpect(content().string(containsString("参数校验未通过")))
                .andExpect(content().string(containsString("cellSize 需在 80 到 400 之间")))
                .andExpect(content().string(containsString("请输入 glyphHeight")));
    }

    private FontSizePresetConfigForm sampleForm() {
        FontSizePresetConfigForm form = new FontSizePresetConfigForm();
        form.setStandardPresets(List.of(
                standard(FontSizeLevel.SMALL, 154, 0.15d),
                standard(FontSizeLevel.MEDIUM, 180, 0.14d),
                standard(FontSizeLevel.LARGE, 206, 0.13d)
        ));
        form.setCompactPresets(List.of(
                compact(FontSizeLevel.SMALL, 165, 130, 14, 8, -5, 0.03d),
                compact(FontSizeLevel.MEDIUM, 190, 150, 18, 10, -5, 0.035d),
                compact(FontSizeLevel.LARGE, 215, 170, 23, 12, -5, 0.04d)
        ));
        return form;
    }

    private StandardFontSizePresetForm standard(FontSizeLevel level, int cellSize, double paddingRatio) {
        StandardFontSizePresetForm form = new StandardFontSizePresetForm();
        form.setFontSizeLevel(level);
        form.setCellSize(cellSize);
        form.setPaddingRatio(paddingRatio);
        return form;
    }

    private CompactFontSizePresetForm compact(FontSizeLevel level,
                                              int glyphHeight,
                                              int targetGlyphHeight,
                                              int lineSpacing,
                                              int glyphSpacing,
                                              int latinInnerSpacingAdjust,
                                              double verticalAlignOffsetRatio) {
        CompactFontSizePresetForm form = new CompactFontSizePresetForm();
        form.setFontSizeLevel(level);
        form.setGlyphHeight(glyphHeight);
        form.setTargetGlyphHeight(targetGlyphHeight);
        form.setLineSpacing(lineSpacing);
        form.setGlyphSpacing(glyphSpacing);
        form.setLatinInnerSpacingAdjust(latinInnerSpacingAdjust);
        form.setVerticalAlignOffsetRatio(verticalAlignOffsetRatio);
        return form;
    }
}
