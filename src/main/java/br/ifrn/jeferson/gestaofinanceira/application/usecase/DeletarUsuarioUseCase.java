package br.ifrn.jeferson.gestaofinanceira.application.usecase;

import br.ifrn.jeferson.gestaofinanceira.domain.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeletarUsuarioUseCase {
    private final UsuarioService usuarioService;

    public void executar(Long id) {
        usuarioService.deletar(id);
    }
}
