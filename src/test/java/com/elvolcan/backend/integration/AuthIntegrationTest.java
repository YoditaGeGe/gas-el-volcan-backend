package com.elvolcan.backend.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.elvolcan.backend.security.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void loginDebeRetornarTokenJwt() throws Exception {
        String body = """
                {
                  "username": "testadmin",
                  "password": "testpass"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void endpointProtegidoDebeRechazarSinToken() throws Exception {
        mockMvc.perform(get("/api/v1/clientes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void endpointProtegidoDebeAceptarConToken() throws Exception {
        String token = obtenerToken();

        mockMvc.perform(get("/api/v1/clientes")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void endpointProtegidoDebeRechazarRolCliente() throws Exception {
        String token = jwtService.generateToken("cliente@example.com", "CLIENTE");

        mockMvc.perform(get("/api/v1/clientes")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    private String obtenerToken() throws Exception {
        String body = """
                {
                  "username": "testadmin",
                  "password": "testpass"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

                return extraerCampoToken(result.getResponse().getContentAsString());
    }

        private String extraerCampoToken(String responseBody) {
                String tokenPrefix = "\"token\":\"";
                int tokenIndex = responseBody.indexOf(tokenPrefix);
                if (tokenIndex < 0) {
                        throw new IllegalStateException("No se encontro token en la respuesta: " + responseBody);
                }
                int tokenStart = tokenIndex + tokenPrefix.length();
                int tokenEnd = responseBody.indexOf('"', tokenStart);
                return responseBody.substring(tokenStart, tokenEnd);
        }
}
