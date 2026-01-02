package br.ifrn.jeferson.gestaofinanceira.application.port.input;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ListarUsuariosUseCase {

    List<UsuarioResponse> listarTodos();

    record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String cpf,
        LocalDate dataNascimento,
        LocalDateTime dataCadastro
    ) {}
}
