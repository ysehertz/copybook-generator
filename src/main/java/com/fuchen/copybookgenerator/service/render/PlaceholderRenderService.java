package com.fuchen.copybookgenerator.service.render;

import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.RenderResult;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;

@Service
public class PlaceholderRenderService implements RenderService {

    @Override
    public RenderResult render(GenerateRequest request, LayoutPlan layoutPlan) {
        RenderResult renderResult = new RenderResult();
        int pageCount = Math.max(layoutPlan.getPageCount(), 1);
        List<String> previewUrls = IntStream.rangeClosed(1, pageCount)
                .mapToObj(page -> "/mock/preview/" + page)
                .toList();
        renderResult.setPreviewUrls(previewUrls);
        return renderResult;
    }
}
