package br.edu.springapiferramentas.controller;

import br.edu.springapiferramentas.model.CategoriaFerramenta;
import br.edu.springapiferramentas.model.Ferramenta;
import br.edu.springapiferramentas.service.FerramentaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/ferramentas")
public class FerramentaController {

    private final FerramentaService service;

    public FerramentaController(FerramentaService service) {
        this.service = service;
    }

    // POST /api/ferramentas
    @PostMapping
    public ResponseEntity<Ferramenta> criar(@Valid @RequestBody Ferramenta ferramenta) {
        Ferramenta salva = service.salvar(ferramenta);
        URI uri = URI.create("/api/ferramentas/" + salva.getId());
        return ResponseEntity.created(uri).body(salva);
    }

    // GET /api/ferramentas
    @GetMapping
    public List<Ferramenta> listar() {
        return service.listarTodos();
    }

    // GET /api/ferramentas/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Ferramenta> buscarPorId(@PathVariable Long id) {
        Ferramenta ferramenta = service.buscarPorId(id);

        if (ferramenta == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ferramenta);
    }

    // PUT /api/ferramentas/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Ferramenta> atualizar(@PathVariable Long id, @Valid @RequestBody Ferramenta ferramenta) {
        Ferramenta existente = service.buscarPorId(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        existente.setCategoria(ferramenta.getCategoria());
        existente.setNome(ferramenta.getNome());
        existente.setValorDiaria(ferramenta.getValorDiaria());
        existente.setEstoque(ferramenta.getEstoque());

        return ResponseEntity.ok(service.salvar(existente));
    }

    // DELETE /api/ferramentas/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!service.existe(id)) {
            return ResponseEntity.notFound().build();
        }

        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/ferramentas/busca?nome=alicate
    @GetMapping("/busca")
    public List<Ferramenta> buscarPorNome(@RequestParam String nome) {
        return service.buscarPorNome(nome);
    }

    // GET /api/ferramentas/categoria/ELETRICA
    @GetMapping("/categoria/{categoria}")
    public List<Ferramenta> buscarPorCategoria(@PathVariable CategoriaFerramenta categoria) {
        return service.buscarPorCategoria(categoria);
    }


    // ---- Emprestar e devolver ----

    @PostMapping("/{id}/emprestar")
    public ResponseEntity<?> emprestar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.emprestar(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/devolver")
    public ResponseEntity<?> devolver(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.devolver(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
