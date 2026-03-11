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
import org.springframework.stereotype.Service;

@Service
public class CopybookGenerationServiceImpl implements CopybookGenerationService {

    private final DictionaryService dictionaryService;
    private final LayoutService layoutService;
    private final RenderService renderService;
    private final ExportService exportService;

    public CopybookGenerationServiceImpl(DictionaryService dictionaryService,
                                         LayoutService layoutService,
                                         RenderService renderService,
                                         ExportService exportService) {
        this.dictionaryService = dictionaryService;
        this.layoutService = layoutService;
        this.renderService = renderService;
        this.exportService = exportService;
    }

    @Override
    public GenerateResult generate(GenerateRequest request) {
        DictionaryScanResult dictionaryScanResult = dictionaryService.scan(request);
        LayoutPlan layoutPlan = layoutService.plan(request, dictionaryScanResult);
        RenderResult renderResult = renderService.render(request, layoutPlan);
        ExportResult exportResult = exportService.export(request, renderResult);

        GenerateResult result = new GenerateResult();
        result.setSuccess(true);
        result.setMessage("已完成占位生成流程，后续阶段将接入真实排版与导出逻辑。");
        result.setTaskId("demo-task");
        result.setPageCount(layoutPlan.getPageCount());
        result.setPreviewUrls(renderResult.getPreviewUrls());
        result.setDownloadUrl(exportResult.getDownloadUrl());
        result.setMissingChars(dictionaryScanResult.getMissingChars());
        result.setSkippedCharCount(dictionaryScanResult.getMissingChars().size());
        return result;
    }
}
