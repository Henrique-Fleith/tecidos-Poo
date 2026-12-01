package com.tecnotecido.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TecidoTest {

    @Test
    void estoqueBaixoQuandoQuantidadeMenorQueMinimo() {
        Tecido t = new Tecido("Algodão Azul", "Algodão", "Azul", "5.00", "21.50", "10.00");
        assertTrue(t.isEstoqueBaixo());
    }

    @Test
    void estoqueBaixoQuandoQuantidadeIgualAoMinimo() {
        Tecido t = new Tecido("Linho", "Linho", "Branco", "8.00", "45.00", "8.00");
        assertTrue(t.isEstoqueBaixo());
    }

    @Test
    void estoqueNormalQuandoQuantidadeMaiorQueMinimo() {
        Tecido t = new Tecido("Seda", "Seda", "Vermelho", "25.50", "129.90", "10.00");
        assertFalse(t.isEstoqueBaixo());
    }
}
