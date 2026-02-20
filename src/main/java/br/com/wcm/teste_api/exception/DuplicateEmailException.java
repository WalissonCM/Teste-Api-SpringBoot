package br.com.wcm.teste_api.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("Email já cadastrado: " + email);
    }
}

