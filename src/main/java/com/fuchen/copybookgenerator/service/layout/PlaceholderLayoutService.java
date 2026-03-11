package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import org.springframework.stereotype.Service;

@Service
public class PlaceholderLayoutService implements LayoutService {

    @Override
    public LayoutPlan plan(GenerateRequest request, DictionaryScanResult dictionaryScanResult) {
        LayoutPlan layoutPlan = new LayoutPlan();
        layoutPlan.setPageCount(1);
        return layoutPlan;
    }
}
