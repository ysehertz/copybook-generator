package com.fuchen.copybookgenerator.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CopybookPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldRenderHomePage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("字帖生成器")));
    }

    @Test
    void shouldRenderMockResultAfterFormSubmit() throws Exception {
        mockMvc.perform(post("/generate")
                        .param("text", "你好")
                        .param("style", "STANDARD")
                        .param("outputFormat", "PNG"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("generateResult"));
    }

    @Test
    void shouldShowValidationErrorWhenTextMissing() throws Exception {
        mockMvc.perform(post("/generate")
                        .param("text", "")
                        .param("style", "STANDARD")
                        .param("outputFormat", "PNG"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("请输入要生成的文本")));
    }
}
