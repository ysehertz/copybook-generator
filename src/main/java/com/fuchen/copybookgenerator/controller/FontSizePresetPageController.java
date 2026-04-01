package com.fuchen.copybookgenerator.controller;

import com.fuchen.copybookgenerator.model.FontSizeLevel;
import com.fuchen.copybookgenerator.model.FontSizePresetConfigForm;
import com.fuchen.copybookgenerator.service.layout.FontSizePresetAdminService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class FontSizePresetPageController {

    private final FontSizePresetAdminService fontSizePresetAdminService;

    public FontSizePresetPageController(FontSizePresetAdminService fontSizePresetAdminService) {
        this.fontSizePresetAdminService = fontSizePresetAdminService;
    }

    @GetMapping("/font-size-config")
    public String index(Model model) {
        if (!model.containsAttribute("fontSizePresetConfigForm")) {
            model.addAttribute("fontSizePresetConfigForm", fontSizePresetAdminService.loadForm());
        }
        populateModel(model);
        return "font-size-config";
    }

    @PostMapping("/font-size-config")
    public String save(@Valid @ModelAttribute("fontSizePresetConfigForm") FontSizePresetConfigForm form,
                       BindingResult bindingResult,
                       Model model) {
        populateModel(model);
        if (bindingResult.hasErrors()) {
            return "font-size-config";
        }

        fontSizePresetAdminService.save(form);
        model.addAttribute("fontSizePresetConfigForm", fontSizePresetAdminService.loadForm());
        model.addAttribute("saveSuccess", true);
        return "font-size-config";
    }

    private void populateModel(Model model) {
        model.addAttribute("fontSizeLevels", FontSizeLevel.values());
    }
}
