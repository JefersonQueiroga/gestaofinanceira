package br.ifrn.jeferson.gestaofinanceira.application.port.input;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface CriarUsuarioUseCase {

    UsuarioResponse criar(CriarUsuarioRequest request);

    record CriarUsuarioRequest(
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
