package br.com.henjilab.assetmanager.controller;

import br.com.henjilab.assetmanager.config.JwtConfig;
import br.com.henjilab.assetmanager.config.SecurityConfig;
import br.com.henjilab.assetmanager.dto.AssetRequest;
import br.com.henjilab.assetmanager.dto.AssetResponse;
import br.com.henjilab.assetmanager.exception.AssetNotFoundException;
import br.com.henjilab.assetmanager.service.AssetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AssetController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@TestPropertySource(properties = {
        "app.security.username=field.tech",
        "app.security.password=field-password",
        "app.security.jwt.secret=dev-only-secret-change-me-32-chars-minimum"
})
class AssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssetService service;

    @Test
    void createShouldReturnCreatedAsset() throws Exception {
        AssetResponse response = new AssetResponse(1L, "077990",
                "Notebook", "Dell", "Pro 16", "TI",
                "owner.user", "Screen has a small scratch",
                null, null, null, null);
        when(service.create(any(AssetRequest.class))).thenReturn(response);

        mockMvc.perform(post("/assets")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetTag": "077990",
                                  "category": "Notebook",
                                  "brand": "Dell",
                                  "model": "Pro 16",
                                  "location": "TI",
                                  "owner": "owner.user"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.assetTag").value("077990"))
                .andExpect(jsonPath("$.owner").value("owner.user"));
    }

    @Test
    void createShouldReturnBadRequestWhenAssetTagIsInvalid() throws Exception {
        mockMvc.perform(post("/assets")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetTag": "123",
                                  "category": "Notebook",
                                  "brand": "Dell",
                                  "model": "Pro 16",
                                  "location": "TI",
                                  "owner": "owner.user",
                                  "notes" : "Screen has a small scratch"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.assetTag").exists());
    }

    @Test
    void findByIdShouldReturnNotFoundWhenAssetDoesNotExist() throws Exception {
        when(service.findById(99L)).thenThrow(new AssetNotFoundException(99L));

        mockMvc.perform(get("/assets/99").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Asset not found: id 99"));
    }

    @Test
    void listShouldReturnPagedAssets() throws Exception {
        AssetResponse asset = new AssetResponse(1L, "077990",
                "Notebook", "Dell", "Pro 16", "TI",
                "owner.user", "Screen has a small scratch",
                null, null, null, null);
        Page<AssetResponse> page = new PageImpl<>(List.of(asset), PageRequest.of(0, 10), 1);
        when(service.list(any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/assets").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].assetTag").value("077990"))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1));

    }

    @Test
    void listShouldReturnUnauthorizedWhenTokenIsMissing() throws Exception {
        mockMvc.perform(get("/assets"))
                .andExpect(status().isUnauthorized());
    }
}