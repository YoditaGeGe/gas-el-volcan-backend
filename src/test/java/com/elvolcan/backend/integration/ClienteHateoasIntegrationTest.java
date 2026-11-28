package com.elvolcan.backend.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.elvolcan.backend.entity.Cliente;
import com.elvolcan.backend.repository.ClienteRepository;

import net.datafaker.Faker;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClienteHateoasIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    private final Faker faker = new Faker();

    @BeforeEach
    void setUp() {
        clienteRepository.deleteAll();

        Cliente cliente = new Cliente();
        cliente.setNombre(faker.name().fullName());
        cliente.setDireccion(faker.address().streetAddress());
        cliente.setTelefono(faker.phoneNumber().cellPhone());
        cliente.setEmail(faker.internet().emailAddress());

        clienteRepository.save(cliente);
    }

    @Test
    void getClientesDebeRetornarColeccionConLinksHateoas() throws Exception {
        String token = obtenerToken();

        mockMvc.perform(get("/api/v1/clientes")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").isNotEmpty())
                .andExpect(jsonPath("$._embedded.clienteList[0]._links.self.href").isNotEmpty());
    }

    @Test
    void getClientePorIdDebeRetornarLinksHateoas() throws Exception {
        String token = obtenerToken();
        Long id = clienteRepository.findAll().get(0).getId();

        mockMvc.perform(get("/api/v1/clientes/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").isNotEmpty())
                .andExpect(jsonPath("$._links.clientes.href").isNotEmpty())
                .andExpect(jsonPath("$._links.pedidos.href").isNotEmpty());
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
