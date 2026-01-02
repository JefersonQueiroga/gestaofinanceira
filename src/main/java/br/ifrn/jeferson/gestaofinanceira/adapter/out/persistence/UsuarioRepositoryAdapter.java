package br.ifrn.jeferson.gestaofinanceira.adapter.out.persistence;

import br.ifrn.jeferson.gestaofinanceira.application.port.output.UsuarioRepositoryPort;
import br.ifrn.jeferson.gestaofinanceira.domain.entity.Usuario;
import br.ifrn.jeferson.gestaofinanceira.infrastructure.persistence.UsuarioJpaEntity;
import br.ifrn.jeferson.gestaofinanceira.infrastructure.persistence.UsuarioJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository jpaRepository;

    public UsuarioRepositoryAdapter(UsuarioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        var entity = toJpaEntity(usuario);
        var saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Usuario> buscarTodos() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deletar(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existePorEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public boolean existePorCpf(String cpf) {
        return jpaRepository.existsByCpf(cpf);
    }

    private UsuarioJpaEntity toJpaEntity(Usuario domain) {
        var entity = new UsuarioJpaEntity();
        entity.setId(domain.getId());
        entity.setNome(domain.getNome());
        entity.setEmail(domain.getEmail());
        entity.setCpf(domain.getCpf());
        entity.setDataNascimento(domain.getDataNascimento());
        entity.setDataCadastro(domain.getDataCadastro());
        return entity;
    }

    private Usuario toDomain(UsuarioJpaEntity entity) {
        return new Usuario(
                entity.getId(),
                entity.getNome(),
                entity.getEmail(),
                entity.getCpf(),
                entity.getDataNascimento(),
                entity.getDataCadastro()
        );
    }
}
