package br.ifrn.jeferson.gestaofinanceira.adapter.out.persistence;

import br.ifrn.jeferson.gestaofinanceira.application.port.output.UsuarioRepositoryPort;
import br.ifrn.jeferson.gestaofinanceira.domain.entity.Usuario;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementação em memória do UsuarioRepositoryPort.
 *
 * Esta implementação demonstra a flexibilidade da Arquitetura Hexagonal,
 * permitindo trocar facilmente entre diferentes tecnologias de persistência
 * (PostgreSQL, MongoDB, In-Memory, etc.) sem alterar a lógica de negócio.
 *
 * Uso:
 * - Testes unitários e de integração
 * - Desenvolvimento local sem necessidade de banco de dados
 * - Prototipagem rápida
 * - Demonstrações
 *
 * Ativação:
 * Configure o profile "memory" no application.yml ou via variável de ambiente:
 *
 * application-memory.yml:
 * spring:
 *   profiles:
 *     active: memory
 *
 * Ou via linha de comando:
 * ./mvnw spring-boot:run -Dspring.profiles.active=memory
 *
 * @see PostgreSqlUsuarioRepositoryAdapter Para implementação com PostgreSQL (produção)
 */
@Component
@Profile("memory")  // Ativa apenas quando o profile "memory" estiver ativo
public class InMemoryUsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    // Armazenamento thread-safe em memória
    private final Map<Long, Usuario> database = new ConcurrentHashMap<>();

    // Gerador de IDs sequenciais thread-safe
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Usuario salvar(Usuario usuario) {
        if (usuario.getId() == null) {
            // Novo usuário: gerar ID
            var id = idGenerator.getAndIncrement();
            var novoUsuario = criarUsuarioComId(usuario, id);
            database.put(id, novoUsuario);
            return novoUsuario;
        } else {
            // Atualização: substituir usuário existente
            database.put(usuario.getId(), usuario);
            return usuario;
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public List<Usuario> buscarTodos() {
        return new ArrayList<>(database.values());
    }

    @Override
    public void deletar(Long id) {
        database.remove(id);
    }

    @Override
    public boolean existePorEmail(String email) {
        return database.values().stream()
                .anyMatch(usuario -> usuario.getEmail().equals(email));
    }

    @Override
    public boolean existePorCpf(String cpf) {
        return database.values().stream()
                .anyMatch(usuario -> usuario.getCpf().equals(cpf));
    }

    /**
     * Cria uma nova instância de Usuario com o ID especificado.
     * Necessário porque Usuario não tem setter para ID (imutabilidade).
     */
    private Usuario criarUsuarioComId(Usuario usuario, Long id) {
        var usuarioComId = new Usuario(
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getCpf(),
                usuario.getDataNascimento()
        );
        usuarioComId.setId(id);
        return usuarioComId;
    }

    /**
     * Método utilitário para limpar o banco em memória (útil para testes).
     */
    public void limpar() {
        database.clear();
        idGenerator.set(1);
    }

    /**
     * Método utilitário para obter o tamanho do banco em memória (útil para testes).
     */
    public int tamanho() {
        return database.size();
    }
}
