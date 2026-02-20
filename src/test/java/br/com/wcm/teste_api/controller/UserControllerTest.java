package br.com.wcm.teste_api.controller;

import br.com.wcm.teste_api.dto.UserRequestDTO;
import br.com.wcm.teste_api.dto.UserResponseDTO;
import br.com.wcm.teste_api.exception.DuplicateEmailException;
import br.com.wcm.teste_api.exception.UserNotFoundException;
import br.com.wcm.teste_api.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@DisplayName("UserController - Testes de API")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("GET /usuarios")
    class GetAll {

        @Test
        @DisplayName("Deve retornar 200 e lista de usuários")
        void shouldReturn200AndListOfUsers() throws Exception {
            List<UserResponseDTO> users = List.of(
                    new UserResponseDTO(1L, "João Silva", "joao@email.com", "11999999999"),
                    new UserResponseDTO(2L, "Maria Santos", "maria@email.com", "11888888888")
            );
            when(userService.findAll()).thenReturn(users);

            mockMvc.perform(get("/usuarios"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].nome", is("João Silva")))
                    .andExpect(jsonPath("$[1].nome", is("Maria Santos")));
        }

        @Test
        @DisplayName("Deve retornar 200 e lista vazia quando não há usuários")
        void shouldReturn200AndEmptyList() throws Exception {
            when(userService.findAll()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/usuarios"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("GET /usuarios/{id}")
    class GetById {

        @Test
        @DisplayName("Deve retornar 200 e dados do usuário quando ID existe")
        void shouldReturn200WhenUserExists() throws Exception {
            UserResponseDTO user = new UserResponseDTO(1L, "João Silva", "joao@email.com", "11999999999");
            when(userService.findById(1L)).thenReturn(user);

            mockMvc.perform(get("/usuarios/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(1)))
                    .andExpect(jsonPath("$.nome", is("João Silva")))
                    .andExpect(jsonPath("$.email", is("joao@email.com")))
                    .andExpect(jsonPath("$.telefone", is("11999999999")));
        }

        @Test
        @DisplayName("Deve retornar 404 quando ID não existe")
        void shouldReturn404WhenUserDoesNotExist() throws Exception {
            when(userService.findById(99L)).thenThrow(new UserNotFoundException(99L));

            mockMvc.perform(get("/usuarios/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Usuário não encontrado com id: 99"));
        }
    }

    @Nested
    @DisplayName("POST /usuarios")
    class CreateUser {

        @Test
        @DisplayName("Deve retornar 201 e criar usuário com dados válidos")
        void shouldReturn201WhenDataIsValid() throws Exception {
            UserRequestDTO request = new UserRequestDTO("João Silva", "joao@email.com", "11999999999");
            UserResponseDTO response = new UserResponseDTO(1L, "João Silva", "joao@email.com", "11999999999");
            when(userService.create(any(UserRequestDTO.class))).thenReturn(response);

            mockMvc.perform(post("/usuarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", "/usuarios/1"))
                    .andExpect(jsonPath("$.id", is(1)))
                    .andExpect(jsonPath("$.nome", is("João Silva")));
        }

        @Test
        @DisplayName("Deve retornar 400 quando nome está em branco")
        void shouldReturn400WhenNomeIsBlank() throws Exception {
            UserRequestDTO request = new UserRequestDTO("", "joao@email.com", "11999999999");

            mockMvc.perform(post("/usuarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.nome").exists());
        }

        @Test
        @DisplayName("Deve retornar 400 quando email é inválido")
        void shouldReturn400WhenEmailIsInvalid() throws Exception {
            UserRequestDTO request = new UserRequestDTO("João Silva", "email-invalido", "11999999999");

            mockMvc.perform(post("/usuarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.email").exists());
        }

        @Test
        @DisplayName("Deve retornar 400 quando telefone está em branco")
        void shouldReturn400WhenTelefoneIsBlank() throws Exception {
            UserRequestDTO request = new UserRequestDTO("João Silva", "joao@email.com", "");

            mockMvc.perform(post("/usuarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.telefone").exists());
        }

        @Test
        @DisplayName("Deve retornar 400 quando todos os campos estão inválidos")
        void shouldReturn400WhenAllFieldsAreInvalid() throws Exception {
            UserRequestDTO request = new UserRequestDTO("", "", "");

            mockMvc.perform(post("/usuarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.nome").exists())
                    .andExpect(jsonPath("$.errors.email").exists())
                    .andExpect(jsonPath("$.errors.telefone").exists());
        }

        @Test
        @DisplayName("Deve retornar 409 quando email já está cadastrado")
        void shouldReturn409WhenEmailAlreadyExists() throws Exception {
            UserRequestDTO request = new UserRequestDTO("João Silva", "joao@email.com", "11999999999");
            when(userService.create(any(UserRequestDTO.class)))
                    .thenThrow(new DuplicateEmailException("joao@email.com"));

            mockMvc.perform(post("/usuarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("Email já cadastrado: joao@email.com"));
        }
    }

    @Nested
    @DisplayName("PUT /usuarios/{id}")
    class UpdateUser {

        @Test
        @DisplayName("Deve retornar 200 e atualizar usuário com dados válidos")
        void shouldReturn200WhenUpdateIsSuccessful() throws Exception {
            UserRequestDTO request = new UserRequestDTO("João Atualizado", "joao@email.com", "11777777777");
            UserResponseDTO response = new UserResponseDTO(1L, "João Atualizado", "joao@email.com", "11777777777");
            when(userService.update(eq(1L), any(UserRequestDTO.class))).thenReturn(response);

            mockMvc.perform(put("/usuarios/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome", is("João Atualizado")))
                    .andExpect(jsonPath("$.telefone", is("11777777777")));
        }

        @Test
        @DisplayName("Deve retornar 404 quando ID não existe no update")
        void shouldReturn404WhenUserDoesNotExistOnUpdate() throws Exception {
            UserRequestDTO request = new UserRequestDTO("João Silva", "joao@email.com", "11999999999");
            when(userService.update(eq(99L), any(UserRequestDTO.class)))
                    .thenThrow(new UserNotFoundException(99L));

            mockMvc.perform(put("/usuarios/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /usuarios/{id}")
    class DeleteUser {

        @Test
        @DisplayName("Deve retornar 204 quando usuário é deletado com sucesso")
        void shouldReturn204WhenUserIsDeletedSuccessfully() throws Exception {
            doNothing().when(userService).delete(1L);

            mockMvc.perform(delete("/usuarios/1"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Deve retornar 404 quando ID não existe no delete")
        void shouldReturn404WhenUserDoesNotExistOnDelete() throws Exception {
            doThrow(new UserNotFoundException(99L)).when(userService).delete(99L);

            mockMvc.perform(delete("/usuarios/99"))
                    .andExpect(status().isNotFound());
        }
    }
}

