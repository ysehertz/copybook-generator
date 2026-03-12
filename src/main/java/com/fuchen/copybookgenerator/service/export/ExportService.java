package com.fuchen.copybookgenerator.service.export;

import com.fuchen.copybookgenerator.model.ExportResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.RenderResult;

public interface ExportService {

    ExportResult export(GenerateRequest request, RenderResult renderResult, String taskId);
}
