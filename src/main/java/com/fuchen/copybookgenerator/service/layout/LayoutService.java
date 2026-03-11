package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.LayoutPlan;

public interface LayoutService {

    LayoutPlan plan(GenerateRequest request, DictionaryScanResult dictionaryScanResult);
}
