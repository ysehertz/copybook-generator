package com.fuchen.copybookgenerator.service.render;

import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.RenderResult;

public interface RenderService {

    RenderResult render(GenerateRequest request, LayoutPlan layoutPlan, String taskId);
}
