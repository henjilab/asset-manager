package br.com.henjilab.assetmanager;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AssetFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RabbitTemplate rabbitTemplate;

    @Test
    void fullFlowShouldRecordHistoryInDescendingOrder() throws Exception {
        String longNotes = "x".repeat(1000);

        String created = mockMvc.perform(post("/assets")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetTag": "077990",
                                  "category": "Notebook",
                                  "brand": "Dell",
                                  "model": "Pro 16",
                                  "location": "TI",
                                  "owner": "owner.user",
                                  "notes": "%s"
                                }
                                """.formatted(longNotes)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(patch("/assets/" + id)
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "location": "Suporte"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/assets/" + id).with(jwt()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/assets/" + id + "/history").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].fieldName").value("deleted"))
                .andExpect(jsonPath("$.content[1].fieldName").value("location"))
                .andExpect(jsonPath("$.content[2].fieldName").value("created"));
    }
}