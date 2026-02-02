package br.edu.ifpb.instagram.controller;

import br.edu.ifpb.instagram.model.dto.UserDto;
import br.edu.ifpb.instagram.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Collections;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void testeListarUsuarios() throws Exception {
        // Preparando um usuário falso pra retornar na lista
        UserDto userDto = new UserDto(1L, "Nome Teste", "user_teste", "email@teste.com", null, null);
        List<UserDto> listaFalsa = Collections.singletonList(userDto);

        // Ensinando o mock
        Mockito.when(userService.findAll()).thenReturn(listaFalsa);

        // Chamando a rota GET /users
        mockMvc.perform(MockMvcRequestBuilders.get("/users"))
                .andExpect(MockMvcResultMatchers.status().isOk()) // Espero 200 OK
                // Verificando se o primeiro item da lista (posição 0) tem o username certo
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].username").value("user_teste"));
    }
}