package br.ifrn.jeferson.gestaofinanceira.adapters.in.rest.dto;

import br.ifrn.jeferson.gestaofinanceira.adapters.in.rest.validation.CPF;
import br.ifrn.jeferson.gestaofinanceira.domain.model.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String nome;

    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ser válido")
    private String email;

    @NotBlank(message = "CPF é obrigatório")
    @CPF(message = "CPF inválido")
    private String cpf;

    @NotNull(message = "Data de nascimento é obrigatória")
    @Past(message = "Data de nascimento deve ser no passado")
    private LocalDate dataNascimento;

    public Usuario toDomain() {
        return Usuario.builder()
                .nome(this.nome)
                .email(this.email)
                .cpf(this.cpf)
                .dataNascimento(this.dataNascimento)
                .build();
    }
}
