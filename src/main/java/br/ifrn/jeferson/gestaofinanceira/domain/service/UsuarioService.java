package br.ifrn.jeferson.gestaofinanceira.domain.service;

import br.ifrn.jeferson.gestaofinanceira.domain.model.Usuario;
import br.ifrn.jeferson.gestaofinanceira.domain.repository.UsuarioRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public Usuario criar(Usuario usuario) {
        validarEmailUnico(usuario.getEmail(), null);
        validarCpfUnico(usuario.getCpf(), null);

        usuario = Usuario.builder()
                .nome(usuario.getNome())
                .email(usuario.getEmail())
                .cpf(usuario.getCpf())
                .dataNascimento(usuario.getDataNascimento())
                .dataCadastro(LocalDateTime.now())
                .build();

        return usuarioRepositoryPort.salvar(usuario);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepositoryPort.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com id: " + id));
    }

    public List<Usuario> listarTodos() {
        return usuarioRepositoryPort.buscarTodos();
    }

    public Usuario atualizar(Long id, Usuario usuarioAtualizado) {
        Usuario usuario = buscarPorId(id);

        validarEmailUnico(usuarioAtualizado.getEmail(), id);
        validarCpfUnico(usuarioAtualizado.getCpf(), id);

        usuario.atualizarDados(
                usuarioAtualizado.getNome(),
                usuarioAtualizado.getEmail(),
                usuarioAtualizado.getCpf(),
                usuarioAtualizado.getDataNascimento()
        );

        return usuarioRepositoryPort.salvar(usuario);
    }

    public void deletar(Long id) {
        buscarPorId(id);
        usuarioRepositoryPort.deletar(id);
    }

    private void validarEmailUnico(String email, Long idExcluido) {
        if (usuarioRepositoryPort.existePorEmail(email)) {
            Usuario usuarioExistente = usuarioRepositoryPort.buscarTodos().stream()
                    .filter(u -> u.getEmail().equals(email))
                    .findFirst()
                    .orElse(null);

            if (usuarioExistente != null && !usuarioExistente.getId().equals(idExcluido)) {
                throw new IllegalArgumentException("Email já cadastrado: " + email);
            }
        }
    }

    private void validarCpfUnico(String cpf, Long idExcluido) {
        if (usuarioRepositoryPort.existePorCpf(cpf)) {
            Usuario usuarioExistente = usuarioRepositoryPort.buscarTodos().stream()
                    .filter(u -> u.getCpf().equals(cpf))
                    .findFirst()
                    .orElse(null);

            if (usuarioExistente != null && !usuarioExistente.getId().equals(idExcluido)) {
                throw new IllegalArgumentException("CPF já cadastrado: " + cpf);
            }
        }
    }
}
