package br.ifrn.jeferson.gestaofinanceira.application.usecase;

import br.ifrn.jeferson.gestaofinanceira.domain.model.Usuario;
import br.ifrn.jeferson.gestaofinanceira.domain.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AtualizarUsuarioUseCase {
    private final UsuarioService usuarioService;

    public Usuario executar(Long id, Usuario usuario) {
        return usuarioService.atualizar(id, usuario);
    }
}
