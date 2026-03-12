package com.fuchen.copybookgenerator.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GenerateResult;
import com.fuchen.copybookgenerator.model.LayoutPage;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.OutputFormat;
import com.fuchen.copybookgenerator.service.dictionary.DictionaryService;
import com.fuchen.copybookgenerator.service.export.ExportService;
import com.fuchen.copybookgenerator.service.layout.LayoutService;
import com.fuchen.copybookgenerator.service.render.RenderService;
import com.fuchen.copybookgenerator.service.storage.TaskStorageService;
import java.util.List;
import org.junit.jupiter.api.Test;

class CopybookGenerationServiceFailureTest {

    @Test
    void shouldReturnFailureStateWhenRenderFails() {
        DictionaryService dictionaryService = mock(DictionaryService.class);
        LayoutService layoutService = mock(LayoutService.class);
        RenderService renderService = mock(RenderService.class);
        ExportService exportService = mock(ExportService.class);
        TaskStorageService taskStorageService = mock(TaskStorageService.class);

        DictionaryScanResult scanResult = new DictionaryScanResult();
        scanResult.setMissingChars(List.of("A"));
        scanResult.setSkippedCharCount(2);

        LayoutPlan layoutPlan = new LayoutPlan();
        layoutPlan.setPages(List.of(new LayoutPage()));
        layoutPlan.setPageCount(1);

        when(taskStorageService.createTaskId()).thenReturn("task-render-failure");
        when(dictionaryService.scan(org.mockito.ArgumentMatchers.any())).thenReturn(scanResult);
        when(layoutService.plan(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.same(scanResult)))
                .thenReturn(layoutPlan);
        when(renderService.render(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.same(layoutPlan), org.mockito.ArgumentMatchers.eq("task-render-failure")))
                .thenThrow(new IllegalStateException("渲染器异常"));

        CopybookGenerationServiceImpl service = new CopybookGenerationServiceImpl(
                dictionaryService,
                layoutService,
                renderService,
                exportService,
                taskStorageService
        );

        GenerateResult result = service.generate(request("你A", CopybookStyle.STANDARD, OutputFormat.PNG));

        assertFalse(result.isSuccess());
        assertEquals("task-render-failure", result.getTaskId());
        assertEquals(1, result.getPageCount());
        assertEquals("生成失败: 渲染器异常", result.getMessage());
        assertIterableEquals(List.of("A"), result.getMissingChars());
        assertEquals(2, result.getSkippedCharCount());
        assertEquals(List.of(), result.getPreviewUrls());
        assertNull(result.getDownloadUrl());
    }

    private GenerateRequest request(String text, CopybookStyle style, OutputFormat outputFormat) {
        GenerateRequest request = new GenerateRequest();
        request.setText(text);
        request.setStyle(style);
        request.setOutputFormat(outputFormat);
        return request;
    }
}
