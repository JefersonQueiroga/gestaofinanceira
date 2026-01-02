package br.ifrn.jeferson.gestaofinanceira.adapter.out.persistence;

import br.ifrn.jeferson.gestaofinanceira.application.port.output.UsuarioRepositoryPort;
import br.ifrn.jeferson.gestaofinanceira.domain.entity.Usuario;
import br.ifrn.jeferson.gestaofinanceira.infrastructure.persistence.UsuarioJpaEntity;
import br.ifrn.jeferson.gestaofinanceira.infrastructure.persistence.UsuarioJpaRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adapter de persistência usando PostgreSQL com JPA/Hibernate.
 *
 * Esta é a implementação PADRÃO (@Primary) para PRODUÇÃO.
 * Converte entre objetos de domínio (Usuario) e entidades JPA (UsuarioJpaEntity).
 *
 * Arquitetura Hexagonal:
 * - Implementa a porta de saída (UsuarioRepositoryPort)
 * - Isola o domínio dos detalhes de persistência do PostgreSQL
 * - Permite trocar facilmente a tecnologia de banco de dados
 *
 * Ativação:
 * - Ativo por padrão (sem profile ou qualquer profile diferente de "memory")
 * - Requer PostgreSQL configurado em application.properties
 *
 * @see InMemoryUsuarioRepositoryAdapter Para implementação em memória (testes/desenvolvimento)
 */
@Component
@Primary  // Implementação padrão (produção com PostgreSQL)
public class PostgreSqlUsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository jpaRepository;

    public PostgreSqlUsuarioRepositoryAdapter(UsuarioJpaRepository jpaRepository) {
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
