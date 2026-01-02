# Gestão Financeira - Arquitetura Hexagonal

Projeto Spring Boot implementando **Arquitetura Hexagonal (Ports and Adapters)** para gestão de usuários.

## Arquitetura Hexagonal

A Arquitetura Hexagonal, também conhecida como **Ports and Adapters**, foi criada por Alistair Cockburn com o objetivo de isolar a lógica de negócio (domínio) de dependências externas como frameworks, bancos de dados e APIs.

### Princípios Fundamentais

1. **Domínio no Centro**: A lógica de negócio é independente de frameworks
2. **Dependências Apontam para Dentro**: Todas as dependências apontam para o domínio
3. **Portas (Interfaces)**: Definem contratos de comunicação
4. **Adaptadores**: Implementam as portas para tecnologias específicas

## Estrutura do Projeto

```
src/main/java/br/ifrn/jeferson/gestaofinanceira/
│
├── domain/                          # NÚCLEO - Lógica de Negócio Pura
│   └── entity/
│       └── Usuario.java             # Entidade com validações e comportamentos
│
├── application/                     # CASOS DE USO (Lógica de Aplicação)
│   ├── port/
│   │   ├── input/                   # Portas Primárias (Entrada)
│   │   │   ├── CriarUsuarioUseCase.java
│   │   │   ├── BuscarUsuarioUseCase.java
│   │   │   ├── ListarUsuariosUseCase.java
│   │   │   ├── AtualizarUsuarioUseCase.java
│   │   │   └── DeletarUsuarioUseCase.java
│   │   │
│   │   └── output/                  # Portas Secundárias (Saída)
│   │       └── UsuarioRepositoryPort.java
│   │
│   └── service/                     # Implementação dos Use Cases
│       └── UsuarioService.java
│
├── adapter/                         # ADAPTADORES (Implementações Concretas)
│   ├── in/                          # Adaptadores de Entrada (Drivers)
│   │   └── rest/
│   │       ├── UsuarioController.java
│   │       ├── HealthController.java
│   │       ├── dto/
│   │       │   └── UsuarioRequestDTO.java
│   │       ├── exception/
│   │       │   ├── GlobalExceptionHandler.java
│   │       │   └── ErrorResponse.java
│   │       └── validation/
│   │           ├── CPF.java
│   │           └── CPFValidator.java
│   │
│   └── out/                         # Adaptadores de Saída (Driven)
│       └── persistence/
│           ├── PostgreSqlUsuarioRepositoryAdapter.java  # Adapter para PostgreSQL
│           └── InMemoryUsuarioRepositoryAdapter.java    # Adapter para memória
│
└── infrastructure/                  # INFRAESTRUTURA (Detalhes Técnicos)
    └── persistence/
        ├── UsuarioJpaEntity.java    # Entidade JPA
        └── UsuarioJpaRepository.java # Repository Spring Data
```

## Fluxo de Dados

### Requisição HTTP até Resposta

```
[Cliente HTTP]
      │
      ↓
┌─────────────────────────────────────────────────────────────┐
│  ADAPTER IN (REST)                                          │
│  UsuarioController                                          │
│  - Recebe requisição HTTP                                   │
│  - Valida DTO (UsuarioRequestDTO)                          │
│  - Converte DTO para Request do Use Case                    │
└─────────────────────────────────────────────────────────────┘
      │
      ↓
┌─────────────────────────────────────────────────────────────┐
│  APPLICATION (Use Cases)                                     │
│  CriarUsuarioUseCase (Interface)                            │
│  ↓                                                           │
│  UsuarioService (Implementação)                             │
│  - Executa validações de negócio                            │
│  - Chama domínio (Usuario)                                  │
│  - Usa porta de saída (UsuarioRepositoryPort)              │
└─────────────────────────────────────────────────────────────┘
      │
      ↓
┌─────────────────────────────────────────────────────────────┐
│  DOMAIN (Entidades)                                         │
│  Usuario                                                     │
│  - Validações de negócio no construtor                      │
│  - Comportamentos (ex: atualizarDados)                     │
│  - SEM dependências externas                                │
└─────────────────────────────────────────────────────────────┘
      │
      ↓
┌─────────────────────────────────────────────────────────────┐
│  APPLICATION PORT (Interface de Saída)                      │
│  UsuarioRepositoryPort                                      │
│  - Define contrato (salvar, buscar, etc.)                   │
└─────────────────────────────────────────────────────────────┘
      │
      ↓
┌─────────────────────────────────────────────────────────────┐
│  ADAPTER OUT (Persistência)                                 │
│  PostgreSqlUsuarioRepositoryAdapter                         │
│  - Implementa UsuarioRepositoryPort                         │
│  - Converte Usuario (domínio) para UsuarioJpaEntity (JPA)  │
│  - Delega para UsuarioJpaRepository (Spring Data)          │
└─────────────────────────────────────────────────────────────┘
      │
      ↓
┌─────────────────────────────────────────────────────────────┐
│  INFRASTRUCTURE (JPA)                                       │
│  UsuarioJpaEntity + UsuarioJpaRepository                   │
│  - Detalhes técnicos do banco de dados                     │
└─────────────────────────────────────────────────────────────┘
      │
      ↓
  [PostgreSQL]
```

## Componentes Principais

### 1. Domain (Domínio)

**Responsabilidade**: Lógica de negócio pura

**Características**:
- Sem anotações de frameworks (apenas lógica pura)
- Validações de negócio no construtor
- Comportamentos que modificam estado
- Sem dependências externas

### 2. Application Ports (Portas)

**Responsabilidade**: Definir contratos de comunicação

#### Portas de Entrada (Input Ports)
Interfaces que definem os casos de uso da aplicação. Cada use case possui:
- Método de execução
- Record de Request (dados de entrada)
- Record de Response (dados de saída)

#### Portas de Saída (Output Ports)
Interfaces que definem contratos para operações externas como persistência, mensageria, etc.

### 3. Application Services

**Responsabilidade**: Orquestrar casos de uso

Os services implementam as portas de entrada (Use Cases) e utilizam as portas de saída (Repository Ports). Coordenam o fluxo entre domínio e infraestrutura sem conhecer detalhes de implementação.

### 4. Adapters (Adaptadores)

#### Adapters de Entrada (REST)
Adaptam requisições HTTP para chamadas aos Use Cases. Responsáveis por:
- Receber requisições HTTP
- Validar DTOs
- Converter DTOs para objetos de domínio
- Retornar respostas HTTP

#### Adapters de Saída (Persistência)
Implementam as portas de saída, adaptando chamadas do domínio para tecnologias específicas. Responsáveis por:
- Implementar interfaces de repositório
- Converter objetos de domínio para entidades de infraestrutura
- Delegar operações para frameworks específicos (JPA, MongoDB, etc.)

## Múltiplas Implementações (Adaptadores Intercambiáveis)

Uma das grandes vantagens da Arquitetura Hexagonal é a possibilidade de ter múltiplas implementações da mesma porta.

### Implementações Disponíveis de UsuarioRepositoryPort

**1. PostgreSQL (Produção)**
- Implementação padrão usando JPA e PostgreSQL
- Anotada com `@Primary`
- Ativa por padrão

**2. In-Memory (Testes e Desenvolvimento)**
- Implementação usando HashMap em memória
- Anotada com `@Profile("memory")`
- Ativa apenas quando profile "memory" está configurado
- Útil para testes rápidos sem banco de dados

Para alternar entre implementações, configure o profile apropriado em `application.yml` ou via linha de comando.

## Benefícios da Arquitetura Hexagonal

### 1. Testabilidade
Fácil criação de mocks e testes unitários sem dependências externas.

### 2. Flexibilidade
Troca de tecnologias sem impacto no domínio:
- Banco de dados (PostgreSQL, MongoDB, etc.)
- APIs (REST, GraphQL, gRPC)
- Mensageria (RabbitMQ, Kafka)

### 3. Manutenibilidade
- Lógica de negócio isolada e testável
- Mudanças em frameworks não afetam o domínio
- Cada camada tem responsabilidade clara

### 4. Independência de Frameworks
- Domínio sem dependências do Spring, JPA, etc.
- Possibilidade de migrar para outros frameworks facilmente

### 5. Princípios SOLID
Implementação natural dos princípios:
- Single Responsibility
- Open/Closed
- Liskov Substitution
- Interface Segregation
- Dependency Inversion

## Como Executar

### Pré-requisitos
- Java 21+
- PostgreSQL 14+
- Maven 3.8+

### Configuração do Banco de Dados
Configure as credenciais do PostgreSQL em `src/main/resources/application.properties`:
- URL do banco de dados
- Usuário
- Senha

### Executar a Aplicação

**Modo Produção (PostgreSQL):**
```bash
./mvnw spring-boot:run
```

**Modo Desenvolvimento (In-Memory):**
```bash
./mvnw spring-boot:run -Dspring.profiles.active=memory
```

## Endpoints da API

### Operações Disponíveis

**Criar Usuário**
- Método: POST
- Endpoint: `/api/usuarios`
- Requer: nome, email, cpf, dataNascimento

**Buscar Usuário**
- Método: GET
- Endpoint: `/api/usuarios/{id}`

**Listar Usuários**
- Método: GET
- Endpoint: `/api/usuarios`

**Atualizar Usuário**
- Método: PUT
- Endpoint: `/api/usuarios/{id}`
- Requer: nome, email, cpf, dataNascimento

**Deletar Usuário**
- Método: DELETE
- Endpoint: `/api/usuarios/{id}`


## Referências

- [Alistair Cockburn - Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/)
- [Clean Architecture - Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)

## Licença

Este projeto é um exemplo educacional de Arquitetura Hexagonal
