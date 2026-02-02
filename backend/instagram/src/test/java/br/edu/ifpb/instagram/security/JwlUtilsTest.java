package br.edu.ifpb.instagram.security;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

class JwtUtilsTest {

    // Instanciando a classe direto, já que ela não tem injeção de dependência complexa
    private JwtUtils jwtUtils = new JwtUtils();

    @Test
    void testeGerarTokenEValidar() {
        // Simulando uma autenticação do Spring Security
        Authentication auth = new UsernamePasswordAuthenticationToken("usuarioEstudante", null);

        // Gerando o token
        String tokenGerado = jwtUtils.generateToken(auth);

        // Quero ver o token no console pra ter certeza que gerou
        System.out.println("Token gerado: " + tokenGerado);

        // Testes básicos
        Assertions.assertNotNull(tokenGerado);
        Assertions.assertTrue(tokenGerado.length() > 10, "O token deveria ser uma string longa");

        // Agora vou validar se esse token funciona
        boolean isValido = jwtUtils.validateToken(tokenGerado);
        Assertions.assertTrue(isValido, "O token recém gerado deveria ser válido");
    }

    @Test
    void testeTokenInvalido() {
        String tokenRuim = "token.todo.errado";

        boolean isValido = jwtUtils.validateToken(tokenRuim);

        Assertions.assertFalse(isValido, "Esse token não deveria ser aceito");
    }
}