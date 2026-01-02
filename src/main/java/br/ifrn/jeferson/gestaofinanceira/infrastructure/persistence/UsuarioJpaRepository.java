package br.ifrn.jeferson.gestaofinanceira.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioJpaRepository extends JpaRepository<UsuarioJpaEntity, Long> {
    boolean existsByEmail(String email);
    boolean existsByCpf(String cpf);
}
