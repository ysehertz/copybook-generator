package com.fuchen.copybookgenerator.service.dictionary;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import com.fuchen.copybookgenerator.model.DictionaryScanResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class FileSystemDictionaryService implements DictionaryService {

    private final CopybookProperties copybookProperties;

    public FileSystemDictionaryService(CopybookProperties copybookProperties) {
        this.copybookProperties = copybookProperties;
    }

    @Override
    public DictionaryScanResult scan(GenerateRequest request) {
        Path styleDirectory = copybookProperties.resolveStyleDirectory(request.getStyle());
        List<String> renderableChars = new ArrayList<>();
        Set<String> missingChars = new LinkedHashSet<>();

        request.getText().codePoints()
                .filter(codePoint -> !Character.isWhitespace(codePoint))
                .mapToObj(codePoint -> String.valueOf(Character.toChars(codePoint)))
                .forEach(character -> {
                    Path glyphPath = styleDirectory.resolve(character + ".png");
                    if (Files.exists(glyphPath)) {
                        renderableChars.add(character);
                    } else {
                        missingChars.add(character);
                    }
                });

        DictionaryScanResult result = new DictionaryScanResult();
        result.setRenderableChars(renderableChars);
        result.setMissingChars(new ArrayList<>(missingChars));
        return result;
    }
}
