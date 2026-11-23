package br.edu.springapiferramentas.repository;

import br.edu.springapiferramentas.model.CategoriaFerramenta;
import br.edu.springapiferramentas.model.Ferramenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FerramentaRepository extends JpaRepository<Ferramenta, Long> {

    List<Ferramenta> findByNomeContainingIgnoreCase(String nome);

    List<Ferramenta> findByCategoria(CategoriaFerramenta categoria);
}
