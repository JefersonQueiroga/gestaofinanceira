package br.ifrn.jeferson.gestaofinanceira.adapters.out.jpa;

import br.ifrn.jeferson.gestaofinanceira.adapters.out.jpa.entity.UsuarioEntity;
import br.ifrn.jeferson.gestaofinanceira.domain.model.Usuario;
import br.ifrn.jeferson.gestaofinanceira.domain.repository.UsuarioRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {
    private final SpringDataUsuarioRepository springDataUsuarioRepository;

    @Override
    public Usuario salvar(Usuario usuario) {
        UsuarioEntity entity = UsuarioEntity.fromDomain(usuario);
        UsuarioEntity saved = springDataUsuarioRepository.save(entity);
        return saved.toDomain();
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return springDataUsuarioRepository.findById(id)
                .map(UsuarioEntity::toDomain);
    }

    @Override
    public List<Usuario> buscarTodos() {
        return springDataUsuarioRepository.findAll()
                .stream()
                .map(UsuarioEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deletar(Long id) {
        springDataUsuarioRepository.deleteById(id);
    }

    @Override
    public boolean existePorEmail(String email) {
        return springDataUsuarioRepository.existsByEmail(email);
    }

    @Override
    public boolean existePorCpf(String cpf) {
        return springDataUsuarioRepository.existsByCpf(cpf);
    }
}
