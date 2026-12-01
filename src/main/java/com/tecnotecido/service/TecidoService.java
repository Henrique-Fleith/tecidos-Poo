package com.tecnotecido.service;

import com.tecnotecido.exception.TecidoNaoEncontradoException;
import com.tecnotecido.model.Tecido;
import com.tecnotecido.repository.TecidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class TecidoService {

    private final TecidoRepository repository;

    public TecidoService(TecidoRepository repository) {
        this.repository = repository;
    }

    // ---------- CRUD ----------

    @Transactional(readOnly = true)
    public List<Tecido> listarTodos() {
        return repository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Tecido buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new TecidoNaoEncontradoException(id));
    }

    public Tecido salvar(Tecido tecido) {
        tecido.setId(null);
        return repository.save(tecido);
    }

    public Tecido atualizar(Long id, Tecido dados) {
        Tecido existente = buscarPorId(id);
        existente.setNome(dados.getNome());
        existente.setTipo(dados.getTipo());
        existente.setCor(dados.getCor());
        existente.setQuantidade(dados.getQuantidade());
        existente.setPrecoPorMetro(dados.getPrecoPorMetro());
        existente.setEstoqueMinimo(dados.getEstoqueMinimo());
        return repository.save(existente);
    }

    public void excluir(Long id) {
        Tecido existente = buscarPorId(id);
        repository.delete(existente);
    }

    // ---------- Dados do dashboard e do assistente ----------

    @Transactional(readOnly = true)
    public long totalTiposCadastrados() {
        return repository.count();
    }

    @Transactional(readOnly = true)
    public BigDecimal totalMetrosEmEstoque() {
        return repository.somarQuantidadeTotal();
    }

    @Transactional(readOnly = true)
    public BigDecimal valorTotalEstoque() {
        return repository.somarValorTotalEstoque();
    }

    @Transactional(readOnly = true)
    public long quantidadeComEstoqueBaixo() {
        return repository.contarEstoqueBaixo();
    }

    @Transactional(readOnly = true)
    public List<Tecido> listarEstoqueBaixo() {
        return repository.buscarEstoqueBaixo();
    }

    @Transactional(readOnly = true)
    public List<Tecido> ultimosCadastrados() {
        return repository.findTop5ByOrderByIdDesc();
    }
}
