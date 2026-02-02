package br.edu.ifpb.instagram.repository;

import br.edu.ifpb.instagram.model.entity.UserEntity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import jakarta.persistence.EntityManager;

import java.util.Optional;

@DataJpaTest
// Essa anotação é importante pra usar o banco Docker e não o H2 em memória
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void testeSalvarEBuscarPorUsername() {
        System.out.println("--- Teste de Integração: Salvar Usuário ---");

        // 1. Criar o objeto Java
        UserEntity usuario = new UserEntity();
        usuario.setUsername("paulo_testes");
        usuario.setEmail("paulo@teste.com");
        usuario.setFullName("Paulo Pereira");
        usuario.setEncryptedPassword("123456");

        // 2. Salvar no banco de dados real (dentro da transação de teste)
        UserEntity salvo = userRepository.save(usuario);

        // Verificando se gerou ID
        System.out.println("ID gerado: " + salvo.getId());
        Assertions.assertNotNull(salvo.getId());

        // 3. Tentar buscar esse usuário pelo username
        Optional<UserEntity> encontrado = userRepository.findByUsername("paulo_testes");

        // Verificando se achou
        Assertions.assertTrue(encontrado.isPresent());
        Assertions.assertEquals("paulo@teste.com", encontrado.get().getEmail());
    }

    @Test
    void testeUpdateParcial() {
        // Criando usuário inicial
        UserEntity user = new UserEntity();
        user.setUsername("antes_update");
        user.setFullName("Nome Antigo");
        user.setEmail("email.teste@exemplo.com");
        user.setEncryptedPassword("senha123");
        user = userRepository.save(user); // salvando pra ter ID

        // Testando o método customizado updatePartialUser
        // Vou mudar só o Nome, o resto passo null
        userRepository.updatePartialUser("Nome Novo", null, null, null, user.getId());

        entityManager.clear(); // Limpa o cache para obrigar o findById a ir no banco buscar o dado novo
        
        // Buscando de novo pra ver se atualizou
        UserEntity atualizado = userRepository.findById(user.getId()).get();

        System.out.println("Nome antigo: Nome Antigo | Nome novo: " + atualizado.getFullName());

        Assertions.assertEquals("Nome Novo", atualizado.getFullName());
        Assertions.assertEquals("antes_update", atualizado.getUsername()); // Username não pode ter mudado
    }
}