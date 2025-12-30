package br.ifrn.jeferson.gestaofinanceira.adapters.in.rest;

import br.ifrn.jeferson.gestaofinanceira.adapters.in.rest.dto.UsuarioRequest;
import br.ifrn.jeferson.gestaofinanceira.adapters.in.rest.dto.UsuarioResponse;
import br.ifrn.jeferson.gestaofinanceira.application.usecase.*;
import br.ifrn.jeferson.gestaofinanceira.domain.model.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final CriarUsuarioUseCase criarUsuarioUseCase;
    private final BuscarUsuarioUseCase buscarUsuarioUseCase;
    private final ListarUsuariosUseCase listarUsuariosUseCase;
    private final AtualizarUsuarioUseCase atualizarUsuarioUseCase;
    private final DeletarUsuarioUseCase deletarUsuarioUseCase;

    @PostMapping
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioRequest request) {
        Usuario usuario = criarUsuarioUseCase.executar(request.toDomain());
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.fromDomain(usuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        Usuario usuario = buscarUsuarioUseCase.executar(id);
        return ResponseEntity.ok(UsuarioResponse.fromDomain(usuario));
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listarTodos() {
        List<UsuarioResponse> usuarios = listarUsuariosUseCase.executar()
                .stream()
                .map(UsuarioResponse::fromDomain)
                .collect(Collectors.toList());
        return ResponseEntity.ok(usuarios);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequest request) {
        Usuario usuario = atualizarUsuarioUseCase.executar(id, request.toDomain());
        return ResponseEntity.ok(UsuarioResponse.fromDomain(usuario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        deletarUsuarioUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }
}
