package br.edu.ifpb.instagram.controller;

import br.edu.ifpb.instagram.model.request.LoginRequest;
import br.edu.ifpb.instagram.service.UserService;
import br.edu.ifpb.instagram.service.impl.AuthServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc; // O MockMvc simula as requisições HTTP

    @MockitoBean
    private AuthServiceImpl authService; // Mock do serviço de autenticação

    @MockitoBean
    private UserService userService; // Mock do serviço de usuário

    // Vou usar o ObjectMapper pra transformar Objeto -> JSON
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testeLoginComSucesso() throws Exception {
        // Criando os dados do login
        LoginRequest login = new LoginRequest("meuusuario", "minhasenha");

        // Convertendo pra JSON String
        String jsonBody = objectMapper.writeValueAsString(login);
        System.out.println("JSON enviado: " + jsonBody);

        // Simulando que o service devolve um token quando chamar o authenticate
        Mockito.when(authService.authenticate(Mockito.any())).thenReturn("token_falso_123");

        // Fazendo a requisição POST
        mockMvc.perform(MockMvcRequestBuilders.post("/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON) // Avisando que é JSON
                        .content(jsonBody)) // Corpo da requisição

                // O que eu espero de resposta:
                .andExpect(MockMvcResultMatchers.status().isOk()) // Status 200
                .andExpect(MockMvcResultMatchers.jsonPath("$.token").value("token_falso_123")); // Token no JSON
    }
}