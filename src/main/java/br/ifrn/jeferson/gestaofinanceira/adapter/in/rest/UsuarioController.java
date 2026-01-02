package br.ifrn.jeferson.gestaofinanceira.adapter.in.rest;

import br.ifrn.jeferson.gestaofinanceira.application.port.input.*;
import br.ifrn.jeferson.gestaofinanceira.adapter.in.rest.dto.UsuarioRequestDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final CriarUsuarioUseCase criarUsuarioUseCase;
    private final BuscarUsuarioUseCase buscarUsuarioUseCase;
    private final ListarUsuariosUseCase listarUsuariosUseCase;
    private final AtualizarUsuarioUseCase atualizarUsuarioUseCase;
    private final DeletarUsuarioUseCase deletarUsuarioUseCase;

    public UsuarioController(
            CriarUsuarioUseCase criarUsuarioUseCase,
            BuscarUsuarioUseCase buscarUsuarioUseCase,
            ListarUsuariosUseCase listarUsuariosUseCase,
            AtualizarUsuarioUseCase atualizarUsuarioUseCase,
            DeletarUsuarioUseCase deletarUsuarioUseCase) {
        this.criarUsuarioUseCase = criarUsuarioUseCase;
        this.buscarUsuarioUseCase = buscarUsuarioUseCase;
        this.listarUsuariosUseCase = listarUsuariosUseCase;
        this.atualizarUsuarioUseCase = atualizarUsuarioUseCase;
        this.deletarUsuarioUseCase = deletarUsuarioUseCase;
    }

    @PostMapping
    public ResponseEntity<CriarUsuarioUseCase.UsuarioResponse> criar(@Valid @RequestBody UsuarioRequestDTO dto) {
        var request = new CriarUsuarioUseCase.CriarUsuarioRequest(
                dto.nome(),
                dto.email(),
                dto.cpf(),
                dto.dataNascimento()
        );
        var response = criarUsuarioUseCase.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BuscarUsuarioUseCase.UsuarioResponse> buscarPorId(@PathVariable Long id) {
        var response = buscarUsuarioUseCase.buscarPorId(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ListarUsuariosUseCase.UsuarioResponse>> listarTodos() {
        var response = listarUsuariosUseCase.listarTodos();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AtualizarUsuarioUseCase.UsuarioResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequestDTO dto) {
        var request = new AtualizarUsuarioUseCase.AtualizarUsuarioRequest(
                dto.nome(),
                dto.email(),
                dto.cpf(),
                dto.dataNascimento()
        );
        var response = atualizarUsuarioUseCase.atualizar(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        deletarUsuarioUseCase.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
