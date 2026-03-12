package com.fuchen.copybookgenerator.service;

import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.ExportResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GenerateResult;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.RenderResult;
import com.fuchen.copybookgenerator.service.dictionary.DictionaryService;
import com.fuchen.copybookgenerator.service.export.ExportService;
import com.fuchen.copybookgenerator.service.layout.LayoutService;
import com.fuchen.copybookgenerator.service.render.RenderService;
import com.fuchen.copybookgenerator.service.storage.TaskStorageService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CopybookGenerationServiceImpl implements CopybookGenerationService {

    private final DictionaryService dictionaryService;
    private final LayoutService layoutService;
    private final RenderService renderService;
    private final ExportService exportService;
    private final TaskStorageService taskStorageService;

    public CopybookGenerationServiceImpl(DictionaryService dictionaryService,
                                         LayoutService layoutService,
                                         RenderService renderService,
                                         ExportService exportService,
                                         TaskStorageService taskStorageService) {
        this.dictionaryService = dictionaryService;
        this.layoutService = layoutService;
        this.renderService = renderService;
        this.exportService = exportService;
        this.taskStorageService = taskStorageService;
    }

    @Override
    public GenerateResult generate(GenerateRequest request) {
        String taskId = taskStorageService.createTaskId();
        GenerateResult result = new GenerateResult();
        result.setTaskId(taskId);

        DictionaryScanResult dictionaryScanResult = new DictionaryScanResult();
        LayoutPlan layoutPlan = null;
        RenderResult renderResult = new RenderResult();
        try {
            dictionaryScanResult = dictionaryService.scan(request);
            layoutPlan = layoutService.plan(request, dictionaryScanResult);
            renderResult = renderService.render(request, layoutPlan, taskId);
            ExportResult exportResult = exportService.export(request, renderResult, taskId);

            result.setSuccess(true);
            result.setMessage("已完成字帖生成。");
            result.setPageCount(layoutPlan.getPageCount());
            result.setPreviewUrls(renderResult.getPreviewUrls());
            result.setDownloadUrl(exportResult.getDownloadUrl());
        } catch (RuntimeException ex) {
            result.setSuccess(false);
            result.setMessage("生成失败: " + ex.getMessage());
            result.setPageCount(layoutPlan == null ? 0 : layoutPlan.getPageCount());
            result.setPreviewUrls(renderResult.getPreviewUrls() == null ? List.of() : renderResult.getPreviewUrls());
            result.setDownloadUrl(null);
        }

        result.setMissingChars(dictionaryScanResult.getMissingChars());
        result.setSkippedCharCount(dictionaryScanResult.getSkippedCharCount());
        return result;
    }
}
