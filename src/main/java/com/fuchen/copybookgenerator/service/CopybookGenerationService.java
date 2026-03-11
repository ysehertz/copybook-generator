package com.fuchen.copybookgenerator.service;

import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GenerateResult;

public interface CopybookGenerationService {

    GenerateResult generate(GenerateRequest request);
}
