package br.edu.ifpb.instagram.service.impl;

import br.edu.ifpb.instagram.exception.FieldAlreadyExistsException;
import br.edu.ifpb.instagram.model.dto.UserDto;
import br.edu.ifpb.instagram.model.entity.UserEntity;
import br.edu.ifpb.instagram.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

// Estou usando o MockitoExtension para não precisar subir o Spring todo
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    // Mockando o repositório porque não quero ir no banco de dados agora
    @Mock
    private UserRepository userRepository;

    // Mockando o encoder de senha
    @Mock
    private PasswordEncoder passwordEncoder;

    // Injetando os mocks dentro do meu Service (que é quem eu quero testar)
    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void testeCriarUsuarioComSucesso() {
        System.out.println("Iniciando teste: criarUsuarioComSucesso");

        // 1. PREPARAÇÃO (Cenário)
        // Criando um DTO simulando o que vem do frontend
        UserDto dtoParaSalvar = new UserDto(null, "João da Silva", "joaosilva", "joao@gmail.com", "senha123", null);

        // Configurando o comportamento dos Mocks (ensinando o mock a responder)
        Mockito.when(userRepository.existsByEmail("joao@gmail.com")).thenReturn(false);
        Mockito.when(userRepository.existsByUsername("joaosilva")).thenReturn(false);
        Mockito.when(passwordEncoder.encode("senha123")).thenReturn("senhaCriptografada");

        // Simulando o objeto que o banco devolveria salvo
        UserEntity usuarioSalvo = new UserEntity();
        usuarioSalvo.setId(10L); // Banco gerou o ID 10
        usuarioSalvo.setEmail("joao@gmail.com");
        usuarioSalvo.setUsername("joaosilva");

        // Quando o save for chamado com qualquer UserEntity, retorna o usuarioSalvo
        Mockito.when(userRepository.save(Mockito.any(UserEntity.class))).thenReturn(usuarioSalvo);

        // 2. AÇÃO (Executando o método)
        UserDto resultado = userService.createUser(dtoParaSalvar);

        // 3. VERIFICAÇÃO (Conferindo se deu certo)
        Assertions.assertNotNull(resultado); // Não pode ser nulo
        Assertions.assertEquals("joao@gmail.com", resultado.email()); // Email tem que bater
        Assertions.assertEquals(10L, resultado.id()); // ID tem que ser o retornado pelo banco

        System.out.println("Teste finalizado com sucesso!");
    }

    @Test
    void testeErroAoCriarUsuarioComEmailRepetido() {
        // Cenário: O email já existe no banco
        UserDto dto = new UserDto(null, "Teste", "teste", "jaexiste@email.com", "123", null);

        // Avisando o mock para retornar TRUE quando perguntar se o email existe
        Mockito.when(userRepository.existsByEmail("jaexiste@email.com")).thenReturn(true);

        // Verificando se ele lança a exceção certa
        Assertions.assertThrows(FieldAlreadyExistsException.class, () -> {
            userService.createUser(dto);
        });

        System.out.println("Exceção lançada corretamente para email duplicado.");
    }

    @Test
    void testeBuscarUsuarioPorId() {
        // Criando um usuário fictício
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setFullName("Teste ID");

        // Configurando o mock do findById
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Executando
        UserDto resultado = userService.findById(1L);

        // Verificando
        Assertions.assertEquals("Teste ID", resultado.fullName());
    }
}