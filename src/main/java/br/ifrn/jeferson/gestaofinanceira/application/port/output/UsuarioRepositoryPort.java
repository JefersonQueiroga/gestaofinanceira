package br.ifrn.jeferson.gestaofinanceira.application.port.output;

import br.ifrn.jeferson.gestaofinanceira.domain.entity.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepositoryPort {
    Usuario salvar(Usuario usuario);
    Optional<Usuario> buscarPorId(Long id);
    List<Usuario> buscarTodos();
    void deletar(Long id);
    boolean existePorEmail(String email);
    boolean existePorCpf(String cpf);
}
