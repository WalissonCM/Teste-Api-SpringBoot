package br.com.wcm.teste_api.dto;

import br.com.wcm.teste_api.model.User;

public record UserResponseDTO(
        Long id,
        String nome,
        String email,
        String telefone
) {

    public static UserResponseDTO fromEntity(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getNome(),
                user.getEmail(),
                user.getTelefone()
        );
    }
}

