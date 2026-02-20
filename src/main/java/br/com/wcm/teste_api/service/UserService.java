package br.com.wcm.teste_api.service;

import br.com.wcm.teste_api.dto.UserRequestDTO;
import br.com.wcm.teste_api.dto.UserResponseDTO;
import br.com.wcm.teste_api.exception.DuplicateEmailException;
import br.com.wcm.teste_api.exception.UserNotFoundException;
import br.com.wcm.teste_api.model.User;
import br.com.wcm.teste_api.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponseDTO> findAll() {
        return userRepository.findAll()
                .stream()
                .map(UserResponseDTO::fromEntity)
                .toList();
    }

    public UserResponseDTO findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return UserResponseDTO.fromEntity(user);
    }

    public UserResponseDTO create(UserRequestDTO dto) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new DuplicateEmailException(dto.email());
        }

        User user = new User(dto.nome(), dto.email(), dto.telefone());
        User saved = userRepository.save(user);
        return UserResponseDTO.fromEntity(saved);
    }

    public UserResponseDTO update(Long id, UserRequestDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        userRepository.findByEmail(dto.email())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new DuplicateEmailException(dto.email());
                    }
                });

        user.setNome(dto.nome());
        user.setEmail(dto.email());
        user.setTelefone(dto.telefone());

        User updated = userRepository.save(user);
        return UserResponseDTO.fromEntity(updated);
    }

    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        userRepository.delete(user);
    }
}

