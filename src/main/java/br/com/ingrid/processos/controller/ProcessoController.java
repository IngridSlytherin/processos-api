package br.com.ingrid.processos.controller;

import br.com.ingrid.processos.dto.MovimentacaoRequest;
import br.com.ingrid.processos.dto.ProcessoRequest;
import br.com.ingrid.processos.dto.ProcessoResponse;
import br.com.ingrid.processos.model.StatusProcesso;
import br.com.ingrid.processos.service.ProcessoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Camada HTTP (Spring MVC). Só recebe, valida e repassa para o service.
 */
@RestController
@RequestMapping("/processos")
public class ProcessoController {

    private final ProcessoService service;

    public ProcessoController(ProcessoService service) {
        this.service = service;
    }

    // GET /processos  ou  GET /processos?status=ATIVO
    @GetMapping
    public List<ProcessoResponse> listar(@RequestParam(required = false) StatusProcesso status) {
        return service.listar(status);
    }

    // GET /processos/1
    @GetMapping("/{id}")
    public ProcessoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    // POST /processos  ->  201 Created + cabeçalho Location
    @PostMapping
    public ResponseEntity<ProcessoResponse> criar(@RequestBody @Valid ProcessoRequest dados) {
        ProcessoResponse criado = service.criar(dados);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    // POST /processos/1/movimentacoes
    @PostMapping("/{id}/movimentacoes")
    public ProcessoResponse movimentar(@PathVariable Long id, @RequestBody @Valid MovimentacaoRequest dados) {
        return service.movimentar(id, dados);
    }

    // PATCH /processos/1/arquivar
    @PatchMapping("/{id}/arquivar")
    public ProcessoResponse arquivar(@PathVariable Long id) {
        return service.arquivar(id);
    }
}
