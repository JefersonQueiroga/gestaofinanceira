package br.ifrn.jeferson.gestaofinanceira.application.port.input;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface BuscarUsuarioUseCase {

    UsuarioResponse buscarPorId(Long id);

    record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String cpf,
        LocalDate dataNascimento,
        LocalDateTime dataCadastro
    ) {}
}
