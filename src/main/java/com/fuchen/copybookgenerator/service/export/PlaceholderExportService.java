package com.fuchen.copybookgenerator.service.export;

import com.fuchen.copybookgenerator.model.ExportResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.RenderResult;
import org.springframework.stereotype.Service;

@Service
public class PlaceholderExportService implements ExportService {

    @Override
    public ExportResult export(GenerateRequest request, RenderResult renderResult) {
        ExportResult exportResult = new ExportResult();
        exportResult.setDownloadUrl("/mock/download/demo-task");
        return exportResult;
    }
}
