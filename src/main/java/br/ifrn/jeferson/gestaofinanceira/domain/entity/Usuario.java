package br.ifrn.jeferson.gestaofinanceira.domain.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Usuario {
    private Long id;
    private String nome;
    private String email;
    private String cpf;
    private LocalDate dataNascimento;
    private LocalDateTime dataCadastro;

    public Usuario(String nome, String email, String cpf, LocalDate dataNascimento) {
        validarDados(nome, email, cpf, dataNascimento);
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.dataCadastro = LocalDateTime.now();
    }

    // Construtor completo para reconstrução (ex: do banco de dados)
    public Usuario(Long id, String nome, String email, String cpf, LocalDate dataNascimento, LocalDateTime dataCadastro) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.dataCadastro = dataCadastro;
    }

    public void atualizarDados(String nome, String email, String cpf, LocalDate dataNascimento) {
        validarDados(nome, email, cpf, dataNascimento);
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
    }

    private void validarDados(String nome, String email, String cpf, LocalDate dataNascimento) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email é obrigatório");
        }
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("CPF é obrigatório");
        }
        if (dataNascimento == null) {
            throw new IllegalArgumentException("Data de nascimento é obrigatória");
        }
        if (dataNascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento não pode ser futura");
        }
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getCpf() {
        return cpf;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    // Setter apenas para ID (usado pelo adapter de persistência)
    public void setId(Long id) {
        this.id = id;
    }
}
