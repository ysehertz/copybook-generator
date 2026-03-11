package com.fuchen.copybookgenerator.service.dictionary;

import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;

public interface DictionaryService {

    DictionaryScanResult scan(GenerateRequest request);
}
