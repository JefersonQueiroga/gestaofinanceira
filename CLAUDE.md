# Instruções para Geração de Projetos Spring Boot com Arquitetura Hexagonal

## Visão Geral

Este documento define as diretrizes para gerar projetos Java Spring Boot seguindo a Arquitetura Hexagonal (Ports and Adapters). O objetivo é criar aplicações com a lógica de negócio isolada no centro, desacoplada de dependências externas como bancos de dados, APIs e interfaces de usuário.

## Estrutura de Pacotes Obrigatória

```
src/main/java/com/[empresa]/[projeto]/
├── domain/                          # NÚCLEO - Lógica de negócio pura
│   ├── entity/                      # Entidades de domínio
│   ├── exception/                   # Exceções de domínio
│   └── valueobject/                 # Value Objects (opcional)
│
├── application/                     # PORTAS e Casos de Uso
│   ├── port/
│   │   ├── input/                   # Portas Primárias (interfaces de entrada)
│   │   └── output/                  # Portas Secundárias (interfaces de saída)
│   └── service/                     # Implementação dos casos de uso
│
├── adapter/                         # ADAPTADORES
│   ├── in/                          # Adaptadores Primários
│   │   ├── rest/                    # Controllers REST
│   │   └── web/                     # Controllers Web (opcional)
│   └── out/                         # Adaptadores Secundários
│       ├── persistence/             # Implementação de repositórios
│       └── external/                # Integrações externas (opcional)
│
└── infrastructure/                  # INFRAESTRUTURA
    ├── config/                      # Configurações Spring
    ├── persistence/                 # Entidades JPA e Repositories
    └── security/                    # Configurações de segurança (opcional)
```

## Regras Fundamentais

### 1. Direção das Dependências
- **NUNCA** o domínio deve depender de application, adapter ou infrastructure
- Dependências sempre apontam PARA o domínio, nunca saem dele
- Use injeção de dependência para conectar as camadas

### 2. Camada Domain (Núcleo)
- Contém apenas lógica de negócio pura
- Sem anotações de frameworks (exceto Lombok se necessário)
- Entidades com validações e comportamentos de negócio
- Exceções específicas do domínio

### 3. Camada Application
- Portas Primárias: interfaces que definem os casos de uso
- Portas Secundárias: interfaces para operações de saída (persistência, notificações)
- Services implementam as portas primárias e usam as portas secundárias

### 4. Camada Adapter
- Adaptadores Primários: Controllers REST que chamam os casos de uso
- Adaptadores Secundários: Implementações das portas de saída
- Conversão entre DTOs externos e objetos de domínio

### 5. Camada Infrastructure
- Entidades JPA separadas das entidades de domínio
- Configurações do Spring
- Detalhes técnicos de banco de dados

## Modelo de Implementação

### Entidade de Domínio (domain/entity)

```java
package com.[empresa].[projeto].domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class [Entidade] {
    private Long id;
    // atributos do domínio
    private LocalDateTime dataCriacao;

    public [Entidade](/* parâmetros obrigatórios */) {
        // validações de negócio no construtor
        this.dataCriacao = LocalDateTime.now();
    }

    // Getters
    // Métodos de comportamento do domínio (não apenas setters)
    
    public void [acaoDeNegocio]() {
        // lógica de negócio com validações
        if (/* condição inválida */) {
            throw new IllegalStateException("Mensagem de erro de negócio");
        }
        // alteração de estado
    }
}
```

### Porta Primária - Caso de Uso (application/port/input)

```java
package com.[empresa].[projeto].application.port.input;

public interface [Acao][Entidade]UseCase {
    
    [Entidade]Response [acao]([Acao][Entidade]Request request);

    // Request como inner class ou record
    record [Acao][Entidade]Request(
        // campos necessários
    ) {}

    // Response como inner class ou record
    record [Entidade]Response(
        Long id,
        // campos de retorno
        String status
    ) {}
}
```

### Porta Secundária - Repository (application/port/output)

```java
package com.[empresa].[projeto].application.port.output;

import com.[empresa].[projeto].domain.entity.[Entidade];
import java.util.Optional;
import java.util.List;

public interface [Entidade]RepositoryPort {
    [Entidade] salvar([Entidade] entidade);
    Optional<[Entidade]> buscarPorId(Long id);
    List<[Entidade]> buscarTodos();
    void deletar(Long id);
    boolean existePorId(Long id);
}
```

### Serviço de Aplicação (application/service)

```java
package com.[empresa].[projeto].application.service;

import com.[empresa].[projeto].application.port.input.[Acao][Entidade]UseCase;
import com.[empresa].[projeto].application.port.output.[Entidade]RepositoryPort;
import com.[empresa].[projeto].domain.entity.[Entidade];
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class [Acao][Entidade]Service implements [Acao][Entidade]UseCase {

    private final [Entidade]RepositoryPort repository;

    public [Acao][Entidade]Service([Entidade]RepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public [Entidade]Response [acao]([Acao][Entidade]Request request) {
        // 1. Validações de entrada
        validarRequest(request);
        
        // 2. Criar/manipular entidade de domínio
        var entidade = new [Entidade](/* dados do request */);
        
        // 3. Executar regras de negócio
        entidade.[acaoDeNegocio]();
        
        // 4. Persistir via porta
        var salva = repository.salvar(entidade);
        
        // 5. Converter e retornar resposta
        return new [Entidade]Response(
            salva.getId(),
            // outros campos
        );
    }

    private void validarRequest([Acao][Entidade]Request request) {
        // validações
    }
}
```

### Adaptador Primário - Controller REST (adapter/in/rest)

```java
package com.[empresa].[projeto].adapter.in.rest;

import com.[empresa].[projeto].application.port.input.[Acao][Entidade]UseCase;
import com.[empresa].[projeto].application.port.input.[Acao][Entidade]UseCase.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/[entidades]")
public class [Entidade]Controller {

    private final [Acao][Entidade]UseCase [acao]UseCase;

    public [Entidade]Controller([Acao][Entidade]UseCase [acao]UseCase) {
        this.[acao]UseCase = [acao]UseCase;
    }

    @PostMapping
    public ResponseEntity<[Entidade]Response> criar(@RequestBody [Entidade]RequestDTO dto) {
        var request = new [Acao][Entidade]Request(
            dto.campo1(),
            dto.campo2()
        );
        var response = [acao]UseCase.[acao](request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // DTO para requisição (pode ser record)
    record [Entidade]RequestDTO(
        String campo1,
        String campo2
    ) {}
}
```

### Adaptador Secundário - Repository (adapter/out/persistence)

```java
package com.[empresa].[projeto].adapter.out.persistence;

import com.[empresa].[projeto].application.port.output.[Entidade]RepositoryPort;
import com.[empresa].[projeto].domain.entity.[Entidade];
import com.[empresa].[projeto].infrastructure.persistence.[Entidade]JpaEntity;
import com.[empresa].[projeto].infrastructure.persistence.[Entidade]JpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.List;

@Component
public class [Entidade]RepositoryAdapter implements [Entidade]RepositoryPort {

    private final [Entidade]JpaRepository jpaRepository;

    public [Entidade]RepositoryAdapter([Entidade]JpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public [Entidade] salvar([Entidade] entidade) {
        var entity = toJpaEntity(entidade);
        var saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<[Entidade]> buscarPorId(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<[Entidade]> buscarTodos() {
        return jpaRepository.findAll().stream()
            .map(this::toDomain)
            .toList();
    }

    @Override
    public void deletar(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existePorId(Long id) {
        return jpaRepository.existsById(id);
    }

    // Conversões
    private [Entidade]JpaEntity toJpaEntity([Entidade] domain) {
        var entity = new [Entidade]JpaEntity();
        entity.setId(domain.getId());
        // mapear outros campos
        return entity;
    }

    private [Entidade] toDomain([Entidade]JpaEntity entity) {
        var domain = new [Entidade](/* campos */);
        domain.setId(entity.getId());
        return domain;
    }
}
```

### Entidade JPA (infrastructure/persistence)

```java
package com.[empresa].[projeto].infrastructure.persistence;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "[entidades]")
public class [Entidade]JpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String campo1;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    // Construtor padrão para JPA
    public [Entidade]JpaEntity() {}

    // Getters e Setters
}
```

### JPA Repository (infrastructure/persistence)

```java
package com.[empresa].[projeto].infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface [Entidade]JpaRepository extends JpaRepository<[Entidade]JpaEntity, Long> {
    // Queries customizadas se necessário
}
```

## Checklist de Validação

Ao gerar o projeto, verificar:

- [ ] Domínio não importa classes de outras camadas
- [ ] Entidades de domínio têm comportamentos, não apenas getters/setters
- [ ] Portas são interfaces, não classes concretas
- [ ] Services usam injeção por construtor
- [ ] Controllers usam DTOs, não entidades de domínio
- [ ] Adaptadores de persistência fazem conversão domain ↔ JPA entity
- [ ] Exceções de domínio são específicas e descritivas
- [ ] Testes podem ser escritos para o domínio sem dependências externas

## Dependências Maven Recomendadas

```xml
<dependencies>
    <!-- Spring Boot -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <!-- Database -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Lombok (opcional) -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- Testes -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## Exemplo de Uso

Para gerar um projeto, especifique:

1. **Nome do projeto**: ex: `gestao-pedidos`
2. **Pacote base**: ex: `com.empresa.pedidos`
3. **Entidades principais**: ex: `Pedido`, `Cliente`, `Produto`
4. **Casos de uso**: ex: `CriarPedido`, `ListarPedidos`, `CancelarPedido`

O projeto será gerado seguindo rigorosamente esta estrutura hexagonal.
