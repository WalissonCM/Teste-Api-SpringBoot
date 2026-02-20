package br.com.wcm.teste_api.integration;

import br.com.wcm.teste_api.dto.UserRequestDTO;
import br.com.wcm.teste_api.dto.UserResponseDTO;
import br.com.wcm.teste_api.repository.UserRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("User API - Testes de Integração")
class UserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Nested
    @DisplayName("Ciclo CRUD completo")
    class CrudLifecycle {

        @Test
        @DisplayName("Deve executar o ciclo completo: criar → buscar → atualizar → deletar")
        void shouldExecuteFullCrudLifecycle() throws Exception {
            // 1. CRIAR usuário
            UserRequestDTO createRequest = new UserRequestDTO("João Silva", "joao@email.com", "11999999999");

            MvcResult createResult = mockMvc.perform(post("/usuarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.nome", is("João Silva")))
                    .andExpect(jsonPath("$.email", is("joao@email.com")))
                    .andReturn();

            UserResponseDTO created = objectMapper.readValue(
                    createResult.getResponse().getContentAsString(), UserResponseDTO.class);
            Long userId = created.id();

            // Verificar no banco de dados
            assertThat(userRepository.findById(userId)).isPresent();
            assertThat(userRepository.count()).isEqualTo(1);

            // 2. BUSCAR por ID
            mockMvc.perform(get("/usuarios/" + userId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(userId.intValue())))
                    .andExpect(jsonPath("$.nome", is("João Silva")));

            // 3. ATUALIZAR
            UserRequestDTO updateRequest = new UserRequestDTO("João Atualizado", "joao.novo@email.com", "11777777777");

            mockMvc.perform(put("/usuarios/" + userId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome", is("João Atualizado")))
                    .andExpect(jsonPath("$.email", is("joao.novo@email.com")));

            // Verificar atualização no banco de dados
            assertThat(userRepository.findById(userId).orElseThrow().getNome()).isEqualTo("João Atualizado");

            // 4. DELETAR
            mockMvc.perform(delete("/usuarios/" + userId))
                    .andExpect(status().isNoContent());

            // Verificar remoção no banco de dados
            assertThat(userRepository.findById(userId)).isEmpty();
            assertThat(userRepository.count()).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("Listagem de usuários")
    class ListUsers {

        @Test
        @DisplayName("Deve retornar lista vazia quando não há usuários cadastrados")
        void shouldReturnEmptyListWhenNoUsers() throws Exception {
            mockMvc.perform(get("/usuarios"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("Deve retornar todos os usuários cadastrados")
        void shouldReturnAllUsers() throws Exception {
            // Criar 3 usuários
            createUser("Usuário 1", "user1@email.com", "11111111111");
            createUser("Usuário 2", "user2@email.com", "22222222222");
            createUser("Usuário 3", "user3@email.com", "33333333333");

            mockMvc.perform(get("/usuarios"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(3)));

            // Verificar contagem no banco de dados
            assertThat(userRepository.count()).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("Validação de dados")
    class DataValidation {

        @Test
        @DisplayName("Deve retornar 400 quando nome está em branco")
        void shouldReturn400WhenNomeIsBlank() throws Exception {
            UserRequestDTO request = new UserRequestDTO("", "joao@email.com", "11999999999");

            mockMvc.perform(post("/usuarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.nome").exists());

            // Verificar que nenhum registro foi criado no banco
            assertThat(userRepository.count()).isEqualTo(0);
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

            assertThat(userRepository.count()).isEqualTo(0);
        }

        @Test
        @DisplayName("Deve retornar 400 quando telefone é muito curto")
        void shouldReturn400WhenTelefoneIsTooShort() throws Exception {
            UserRequestDTO request = new UserRequestDTO("João Silva", "joao@email.com", "123");

            mockMvc.perform(post("/usuarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.telefone").exists());

            assertThat(userRepository.count()).isEqualTo(0);
        }

        @Test
        @DisplayName("Deve retornar 400 quando corpo da requisição tem todos os campos inválidos")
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
    }

    @Nested
    @DisplayName("Regras de negócio")
    class BusinessRules {

        @Test
        @DisplayName("Deve retornar 409 quando tentar criar usuário com email duplicado")
        void shouldReturn409WhenDuplicateEmail() throws Exception {
            // Criar primeiro usuário
            createUser("João Silva", "joao@email.com", "11999999999");

            // Tentar criar segundo usuário com mesmo email
            UserRequestDTO duplicateRequest = new UserRequestDTO("Outro João", "joao@email.com", "11888888888");

            mockMvc.perform(post("/usuarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(duplicateRequest)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("Email já cadastrado: joao@email.com"));

            // Verificar que apenas 1 registro existe no banco
            assertThat(userRepository.count()).isEqualTo(1);
        }

        @Test
        @DisplayName("Deve retornar 404 quando buscar ID inexistente")
        void shouldReturn404WhenIdDoesNotExist() throws Exception {
            mockMvc.perform(get("/usuarios/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Usuário não encontrado com id: 999"));
        }

        @Test
        @DisplayName("Deve retornar 404 quando tentar atualizar ID inexistente")
        void shouldReturn404WhenUpdateNonExistentId() throws Exception {
            UserRequestDTO request = new UserRequestDTO("João Silva", "joao@email.com", "11999999999");

            mockMvc.perform(put("/usuarios/999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Deve retornar 404 quando tentar deletar ID inexistente")
        void shouldReturn404WhenDeleteNonExistentId() throws Exception {
            mockMvc.perform(delete("/usuarios/999"))
                    .andExpect(status().isNotFound());
        }
    }

    // Método auxiliar para criar usuário via API
    private void createUser(String nome, String email, String telefone) throws Exception {
        UserRequestDTO request = new UserRequestDTO(nome, email, telefone);
        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }
}

