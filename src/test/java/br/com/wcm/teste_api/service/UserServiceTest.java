package br.com.wcm.teste_api.service;

import br.com.wcm.teste_api.dto.UserRequestDTO;
import br.com.wcm.teste_api.dto.UserResponseDTO;
import br.com.wcm.teste_api.exception.DuplicateEmailException;
import br.com.wcm.teste_api.exception.UserNotFoundException;
import br.com.wcm.teste_api.model.User;
import br.com.wcm.teste_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService - Testes Unitários")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        user = new User(1L, "João Silva", "joao@email.com", "11999999999");
        requestDTO = new UserRequestDTO("João Silva", "joao@email.com", "11999999999");
    }

    @Nested
    @DisplayName("findAll()")
    class FindAll {

        @Test
        @DisplayName("Deve retornar lista de usuários quando existem registros")
        void shouldReturnListOfUsersWhenRecordsExist() {
            User user2 = new User(2L, "Maria Santos", "maria@email.com", "11888888888");
            when(userRepository.findAll()).thenReturn(List.of(user, user2));

            List<UserResponseDTO> result = userService.findAll();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).nome()).isEqualTo("João Silva");
            assertThat(result.get(1).nome()).isEqualTo("Maria Santos");
            verify(userRepository).findAll();
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando não existem registros")
        void shouldReturnEmptyListWhenNoRecordsExist() {
            when(userRepository.findAll()).thenReturn(Collections.emptyList());

            List<UserResponseDTO> result = userService.findAll();

            assertThat(result).isEmpty();
            verify(userRepository).findAll();
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("Deve retornar usuário quando ID existe")
        void shouldReturnUserWhenIdExists() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            UserResponseDTO result = userService.findById(1L);

            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.nome()).isEqualTo("João Silva");
            assertThat(result.email()).isEqualTo("joao@email.com");
            verify(userRepository).findById(1L);
        }

        @Test
        @DisplayName("Deve lançar UserNotFoundException quando ID não existe")
        void shouldThrowUserNotFoundExceptionWhenIdDoesNotExist() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.findById(99L))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessageContaining("99");

            verify(userRepository).findById(99L);
        }
    }

    @Nested
    @DisplayName("create()")
    class Create {

        @Test
        @DisplayName("Deve criar usuário com sucesso quando email não está duplicado")
        void shouldCreateUserSuccessfullyWhenEmailIsNotDuplicated() {
            when(userRepository.existsByEmail("joao@email.com")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenReturn(user);

            UserResponseDTO result = userService.create(requestDTO);

            assertThat(result.nome()).isEqualTo("João Silva");
            assertThat(result.email()).isEqualTo("joao@email.com");
            verify(userRepository).existsByEmail("joao@email.com");
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Deve lançar DuplicateEmailException quando email já está cadastrado")
        void shouldThrowDuplicateEmailExceptionWhenEmailAlreadyExists() {
            when(userRepository.existsByEmail("joao@email.com")).thenReturn(true);

            assertThatThrownBy(() -> userService.create(requestDTO))
                    .isInstanceOf(DuplicateEmailException.class)
                    .hasMessageContaining("joao@email.com");

            verify(userRepository).existsByEmail("joao@email.com");
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("Deve atualizar usuário com sucesso")
        void shouldUpdateUserSuccessfully() {
            UserRequestDTO updateDTO = new UserRequestDTO("João Atualizado", "joao@email.com", "11777777777");
            User updatedUser = new User(1L, "João Atualizado", "joao@email.com", "11777777777");

            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(userRepository.findByEmail("joao@email.com")).thenReturn(Optional.of(user));
            when(userRepository.save(any(User.class))).thenReturn(updatedUser);

            UserResponseDTO result = userService.update(1L, updateDTO);

            assertThat(result.nome()).isEqualTo("João Atualizado");
            assertThat(result.telefone()).isEqualTo("11777777777");
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Deve lançar UserNotFoundException quando ID não existe no update")
        void shouldThrowUserNotFoundExceptionOnUpdateWhenIdDoesNotExist() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.update(99L, requestDTO))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessageContaining("99");

            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Deve lançar DuplicateEmailException quando email pertence a outro usuário")
        void shouldThrowDuplicateEmailExceptionWhenEmailBelongsToAnotherUser() {
            User anotherUser = new User(2L, "Outro Usuário", "joao@email.com", "11666666666");

            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(userRepository.findByEmail("joao@email.com")).thenReturn(Optional.of(anotherUser));

            assertThatThrownBy(() -> userService.update(1L, requestDTO))
                    .isInstanceOf(DuplicateEmailException.class)
                    .hasMessageContaining("joao@email.com");

            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("delete()")
    class Delete {

        @Test
        @DisplayName("Deve deletar usuário com sucesso quando ID existe")
        void shouldDeleteUserSuccessfullyWhenIdExists() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            userService.delete(1L);

            verify(userRepository).delete(user);
        }

        @Test
        @DisplayName("Deve lançar UserNotFoundException quando ID não existe no delete")
        void shouldThrowUserNotFoundExceptionOnDeleteWhenIdDoesNotExist() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.delete(99L))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessageContaining("99");

            verify(userRepository, never()).delete(any(User.class));
        }
    }
}

