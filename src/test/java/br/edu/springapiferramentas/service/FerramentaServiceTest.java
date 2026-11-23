package br.edu.springapiferramentas.service;


import br.edu.springapiferramentas.model.CategoriaFerramenta;
import br.edu.springapiferramentas.model.Ferramenta;
import br.edu.springapiferramentas.repository.FerramentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FerramentaServiceTest {

    @Mock
    private FerramentaRepository repository;

    @InjectMocks
    private FerramentaService service;

    @Test
    void deveEmprestarFerramentaQuandoTemEstoque() throws Exception {
        Ferramenta ferramenta = novaFerramenta(1L, 3);

        when(repository.findById(1L)).thenReturn(Optional.of(ferramenta));
        when(repository.save(any(Ferramenta.class))).thenReturn(ferramenta);

        Ferramenta resultado = service.emprestar(1L);

        assertEquals(2, resultado.getEstoque());
    }

    @Test
    void naoDeveEmprestarFerramentaSemEstoque() {
        Ferramenta ferramenta = novaFerramenta(1L, 0);

        when(repository.findById(1L)).thenReturn(Optional.of(ferramenta));

        assertThrows(Exception.class, () -> service.emprestar(1L));

        verify(repository, never()).save(any(Ferramenta.class));
    }

    @Test
    void naoDeveEmprestarFerramentaInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> service.emprestar(99L));

        verify(repository, never()).save(any(Ferramenta.class));

    }

    @Test
    void naoDeveDevolverFerramentaInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> service.devolver(99L));

        verify(repository, never()).save(any(Ferramenta.class));
    }

    @Test
    void deveDevolverFerramentaAumentandoEstoque() throws Exception {
        Ferramenta ferramenta = novaFerramenta(1L, 2);

        when(repository.findById(1L)).thenReturn(Optional.of(ferramenta));
        when(repository.save(any(Ferramenta.class))).thenReturn(ferramenta);

        Ferramenta resultado = service.devolver(1L);

        assertEquals(3, resultado.getEstoque());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10, 50})
    void deveEmprestarFerramentaDiminuindoEstoqueEmUm(int estoqueInicial) throws Exception {
        Ferramenta ferramenta = novaFerramenta(1L, estoqueInicial);

        when(repository.findById(1L)).thenReturn(Optional.of(ferramenta));
        when(repository.save(any(Ferramenta.class))).thenReturn(ferramenta);

        Ferramenta resultado = service.emprestar(1L);

        assertEquals(estoqueInicial - 1, resultado.getEstoque());
    }

    @Test
    void deveChamarRepositoryUmaUnicaVezAoEmprestar() throws Exception {
        Ferramenta ferramenta = novaFerramenta(1L, 5);

        when(repository.findById(1L)).thenReturn(Optional.of(ferramenta));
        when(repository.save(any(Ferramenta.class))).thenReturn(ferramenta);

        service.emprestar(1L);

        verify(repository,times(1)).findById(1L);
        verify(repository, times(1)).save(any(Ferramenta.class));
    }

    private Ferramenta novaFerramenta(Long id, int estoque) {
        Ferramenta f = new Ferramenta();
        f.setId(id);
        f.setNome("Alicate");
        f.setCategoria(CategoriaFerramenta.ELETRICA);
        f.setEstoque(estoque);
        f.setValorDiaria(new BigDecimal("9.90"));
        return  f;
    }
}
