package com.tecnotecido.service;

import com.tecnotecido.exception.TecidoNaoEncontradoException;
import com.tecnotecido.model.Tecido;
import com.tecnotecido.repository.TecidoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TecidoServiceTest {

    @Mock
    private TecidoRepository repository;

    @InjectMocks
    private TecidoService service;

    private Tecido exemplo() {
        return new Tecido("Algodão Cru", "Algodão", "Bege", "120.00", "18.90", "30.00");
    }

    @Test
    void cadastraTecidoSemReaproveitarId() {
        Tecido novo = exemplo();
        novo.setId(99L);
        when(repository.save(any(Tecido.class))).thenAnswer(inv -> inv.getArgument(0));

        Tecido salvo = service.salvar(novo);

        assertNull(salvo.getId());
        verify(repository).save(novo);
    }

    @Test
    void listaTecidos() {
        when(repository.findAllByOrderByNomeAsc()).thenReturn(List.of(exemplo()));
        assertEquals(1, service.listarTodos().size());
    }

    @Test
    void editaTodosOsCampos() {
        Tecido existente = exemplo();
        existente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Tecido.class))).thenAnswer(inv -> inv.getArgument(0));

        Tecido dados = new Tecido("Seda Pura", "Seda", "Vermelho", "10.00", "99.90", "5.00");
        Tecido atualizado = service.atualizar(1L, dados);

        assertEquals("Seda Pura", atualizado.getNome());
        assertEquals("Seda", atualizado.getTipo());
        assertEquals("Vermelho", atualizado.getCor());
        assertEquals(new BigDecimal("10.00"), atualizado.getQuantidade());
        assertEquals(new BigDecimal("99.90"), atualizado.getPrecoPorMetro());
        assertEquals(new BigDecimal("5.00"), atualizado.getEstoqueMinimo());
    }

    @Test
    void editarTecidoInexistenteLancaExcecao() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        assertThrows(TecidoNaoEncontradoException.class, () -> service.atualizar(42L, exemplo()));
        verify(repository, never()).save(any());
    }

    @Test
    void excluiTecidoExistente() {
        Tecido existente = exemplo();
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.excluir(1L);

        verify(repository).delete(existente);
    }

    @Test
    void excluirTecidoInexistenteLancaExcecao() {
        when(repository.findById(7L)).thenReturn(Optional.empty());
        assertThrows(TecidoNaoEncontradoException.class, () -> service.excluir(7L));
        verify(repository, never()).delete(any());
    }

    @Test
    void retornaTotalDeMetrosEmEstoque() {
        when(repository.somarQuantidadeTotal()).thenReturn(new BigDecimal("193.00"));
        assertEquals(new BigDecimal("193.00"), service.totalMetrosEmEstoque());
    }

    @Test
    void identificaTecidosComEstoqueBaixo() {
        Tecido baixo = new Tecido("Algodão Azul", "Algodão", "Azul", "5.00", "21.50", "10.00");
        when(repository.buscarEstoqueBaixo()).thenReturn(List.of(baixo));
        when(repository.contarEstoqueBaixo()).thenReturn(1L);

        assertEquals(1L, service.quantidadeComEstoqueBaixo());
        assertEquals("Algodão Azul", service.listarEstoqueBaixo().get(0).getNome());
    }
}
