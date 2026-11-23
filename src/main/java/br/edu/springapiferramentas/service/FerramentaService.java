package br.edu.springapiferramentas.service;

import br.edu.springapiferramentas.model.CategoriaFerramenta;
import br.edu.springapiferramentas.model.Ferramenta;
import br.edu.springapiferramentas.repository.FerramentaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FerramentaService {

    private final FerramentaRepository repository;

    public FerramentaService(FerramentaRepository repository) {
        this.repository = repository;
    }

    public List<Ferramenta> listarTodos() {
        return repository.findAll();
    }

    public Ferramenta buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Ferramenta salvar(Ferramenta ferramenta) {
        return repository.save(ferramenta);
    }

    public boolean existe(Long id) {
        return repository.existsById(id);
    }

    public void excluir(Long id) {
        repository.deleteById(id);
    }

    public List<Ferramenta> buscarPorNome(String nome) {
        return repository.findByNomeContainingIgnoreCase(nome);
    }

    public List<Ferramenta> buscarPorCategoria(CategoriaFerramenta categoria) {
        return repository.findByCategoria(categoria);
    }

    // operações

    public Ferramenta emprestar(Long id) throws Exception {
        Ferramenta ferramenta = repository.findById(id).orElseThrow(() -> new Exception("Ferramenta não encontrada"));

        if (!ferramenta.temEstoque()) {
            throw new Exception("Ferramenta sem estoque disponível");
        }

        ferramenta.emprestar();
        return repository.save(ferramenta);

    }

    public Ferramenta devolver(Long id) throws Exception {
        Ferramenta ferramenta = repository.findById(id).orElseThrow(() -> new Exception("Ferramenta não encontrada"));

        ferramenta.devolver();
        return repository.save(ferramenta);

    }
}
