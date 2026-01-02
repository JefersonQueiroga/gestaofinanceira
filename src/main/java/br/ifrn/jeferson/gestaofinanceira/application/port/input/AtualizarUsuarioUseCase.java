package br.ifrn.jeferson.gestaofinanceira.application.port.input;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface AtualizarUsuarioUseCase {

    UsuarioResponse atualizar(Long id, AtualizarUsuarioRequest request);

    record AtualizarUsuarioRequest(
        String nome,
        String email,
        String cpf,
        LocalDate dataNascimento
    ) {}

    record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String cpf,
        LocalDate dataNascimento,
        LocalDateTime dataCadastro
    ) {}
}
