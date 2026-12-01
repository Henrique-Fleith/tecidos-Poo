package com.tecnotecido.repository;

import com.tecnotecido.model.Tecido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface TecidoRepository extends JpaRepository<Tecido, Long> {

    List<Tecido> findAllByOrderByNomeAsc();

    List<Tecido> findTop5ByOrderByIdDesc();

    @Query("select coalesce(sum(t.quantidade), 0) from Tecido t")
    BigDecimal somarQuantidadeTotal();

    @Query("select coalesce(sum(t.quantidade * t.precoPorMetro), 0) from Tecido t")
    BigDecimal somarValorTotalEstoque();

    @Query("select count(t) from Tecido t where t.quantidade <= t.estoqueMinimo")
    long contarEstoqueBaixo();

    @Query("select t from Tecido t where t.quantidade <= t.estoqueMinimo order by t.nome")
    List<Tecido> buscarEstoqueBaixo();
}
