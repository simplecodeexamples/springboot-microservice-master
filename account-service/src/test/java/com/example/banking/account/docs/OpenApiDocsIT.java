package com.example.banking.account.docs;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "eureka.client.enabled=false"
})
class OpenApiDocsIT {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void exposesOpenApiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.info.title").value("Account Service API"))
                .andExpect(jsonPath("$.paths['/api/v1/accounts/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/accounts/details']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/branches']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/customers/{id}']").exists());
    }
}
