package com.fuchen.copybookgenerator.service.render;

import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.RenderResult;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PlaceholderRenderService implements RenderService {

    @Override
    public RenderResult render(GenerateRequest request, LayoutPlan layoutPlan) {
        RenderResult renderResult = new RenderResult();
        renderResult.setPreviewUrls(List.of("/mock/preview/1"));
        return renderResult;
    }
}
