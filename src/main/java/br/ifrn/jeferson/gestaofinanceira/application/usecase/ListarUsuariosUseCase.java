package br.ifrn.jeferson.gestaofinanceira.application.usecase;

import br.ifrn.jeferson.gestaofinanceira.domain.model.Usuario;
import br.ifrn.jeferson.gestaofinanceira.domain.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ListarUsuariosUseCase {
    private final UsuarioService usuarioService;

    public List<Usuario> executar() {
        return usuarioService.listarTodos();
    }
}
