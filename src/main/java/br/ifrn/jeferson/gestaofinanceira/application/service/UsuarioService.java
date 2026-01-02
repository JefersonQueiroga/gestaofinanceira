package br.ifrn.jeferson.gestaofinanceira.application.service;

import br.ifrn.jeferson.gestaofinanceira.application.port.input.*;
import br.ifrn.jeferson.gestaofinanceira.application.port.output.UsuarioRepositoryPort;
import br.ifrn.jeferson.gestaofinanceira.domain.entity.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService implements
        CriarUsuarioUseCase,
        BuscarUsuarioUseCase,
        ListarUsuariosUseCase,
        AtualizarUsuarioUseCase,
        DeletarUsuarioUseCase {

    private final UsuarioRepositoryPort repositoryPort;

    // Aqui que será injetado o repositoryPort correto (PostgreSQL, In-Memory, etc.)
    public UsuarioService(UsuarioRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public CriarUsuarioUseCase.UsuarioResponse criar(CriarUsuarioRequest request) {
        validarEmailUnico(request.email(), null);
        validarCpfUnico(request.cpf(), null);

        var usuario = new Usuario(
                request.nome(),
                request.email(),
                request.cpf(),
                request.dataNascimento()
        );

        var usuarioSalvo = repositoryPort.salvar(usuario);

        return new CriarUsuarioUseCase.UsuarioResponse(
                usuarioSalvo.getId(),
                usuarioSalvo.getNome(),
                usuarioSalvo.getEmail(),
                usuarioSalvo.getCpf(),
                usuarioSalvo.getDataNascimento(),
                usuarioSalvo.getDataCadastro()
        );
    }

    @Override
    public BuscarUsuarioUseCase.UsuarioResponse buscarPorId(Long id) {
        var usuario = repositoryPort.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com id: " + id));

        return new BuscarUsuarioUseCase.UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getCpf(),
                usuario.getDataNascimento(),
                usuario.getDataCadastro()
        );
    }

    @Override
    public List<ListarUsuariosUseCase.UsuarioResponse> listarTodos() {
        return repositoryPort.buscarTodos().stream()
                .map(usuario -> new ListarUsuariosUseCase.UsuarioResponse(
                        usuario.getId(),
                        usuario.getNome(),
                        usuario.getEmail(),
                        usuario.getCpf(),
                        usuario.getDataNascimento(),
                        usuario.getDataCadastro()
                ))
                .toList();
    }

    @Override
    public AtualizarUsuarioUseCase.UsuarioResponse atualizar(Long id, AtualizarUsuarioRequest request) {
        var usuario = repositoryPort.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com id: " + id));

        validarEmailUnico(request.email(), id);
        validarCpfUnico(request.cpf(), id);

        usuario.atualizarDados(
                request.nome(),
                request.email(),
                request.cpf(),
                request.dataNascimento()
        );

        var usuarioAtualizado = repositoryPort.salvar(usuario);

        return new AtualizarUsuarioUseCase.UsuarioResponse(
                usuarioAtualizado.getId(),
                usuarioAtualizado.getNome(),
                usuarioAtualizado.getEmail(),
                usuarioAtualizado.getCpf(),
                usuarioAtualizado.getDataNascimento(),
                usuarioAtualizado.getDataCadastro()
        );
    }

    @Override
    public void deletar(Long id) {
        repositoryPort.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com id: " + id));
        repositoryPort.deletar(id);
    }

    private void validarEmailUnico(String email, Long idExcluido) {
        if (repositoryPort.existePorEmail(email)) {
            Usuario usuarioExistente = repositoryPort.buscarTodos().stream()
                    .filter(u -> u.getEmail().equals(email))
                    .findFirst()
                    .orElse(null);

            if (usuarioExistente != null && !usuarioExistente.getId().equals(idExcluido)) {
                throw new IllegalArgumentException("Email já cadastrado: " + email);
            }
        }
    }

    private void validarCpfUnico(String cpf, Long idExcluido) {
        if (repositoryPort.existePorCpf(cpf)) {
            Usuario usuarioExistente = repositoryPort.buscarTodos().stream()
                    .filter(u -> u.getCpf().equals(cpf))
                    .findFirst()
                    .orElse(null);

            if (usuarioExistente != null && !usuarioExistente.getId().equals(idExcluido)) {
                throw new IllegalArgumentException("CPF já cadastrado: " + cpf);
            }
        }
    }
}
