package com.tecnotecido.service;

import com.tecnotecido.exception.IaIndisponivelException;
import com.tecnotecido.model.Tecido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Único ponto de comunicação com a IA. Monta o contexto com dados reais do banco
 * (via TecidoService/Repository) e envia pergunta + contexto ao Gemini pelo ChatClient.
 */
@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);
    private static final Locale PT_BR = Locale.of("pt", "BR");
    private static final int TAMANHO_MAXIMO_PERGUNTA = 500;

    private final ChatClient chatClient;
    private final TecidoService tecidoService;
    private final String apiKey;

    public AiService(ChatClient chatClient,
                     TecidoService tecidoService,
                     @Value("${GEMINI_API_KEY:}") String apiKey) {
        this.chatClient = chatClient;
        this.tecidoService = tecidoService;
        this.apiKey = apiKey;
    }

    public String perguntar(String pergunta) {
        if (pergunta == null || pergunta.isBlank()) {
            throw new IllegalArgumentException("Digite uma pergunta antes de enviar.");
        }
        if (pergunta.length() > TAMANHO_MAXIMO_PERGUNTA) {
            throw new IllegalArgumentException(
                    "A pergunta é muito longa. Use no máximo " + TAMANHO_MAXIMO_PERGUNTA + " caracteres.");
        }
        if (chaveNaoConfigurada()) {
            throw new IaIndisponivelException(
                    "A chave da API do Gemini não foi configurada. Defina GEMINI_API_KEY no arquivo .env "
                            + "(veja o README) e reinicie a aplicação.");
        }

        // Dados reais do banco. Erros de banco sobem como DataAccessException (tratados no controller).
        String contexto = montarContexto();
        String mensagem = "DADOS DO ESTOQUE (fonte: banco de dados do sistema)\n"
                + contexto
                + "\n\nPERGUNTA DO USUÁRIO:\n" + limpar(pergunta.trim());

        try {
            String resposta = chatClient.prompt()
                    .user(mensagem)
                    .call()
                    .content();
            if (resposta == null || resposta.isBlank()) {
                throw new IaIndisponivelException("A IA não retornou uma resposta. Tente novamente.");
            }
            return resposta.trim();
        } catch (IaIndisponivelException e) {
            throw e;
        } catch (Exception e) {
            log.error("Falha ao consultar o Gemini", e);
            throw new IaIndisponivelException(
                    "O assistente de IA está indisponível no momento. Verifique sua conexão com a internet, "
                            + "a chave da API e o nome do modelo, e tente novamente.", e);
        }
    }

    private boolean chaveNaoConfigurada() {
        return apiKey == null || apiKey.isBlank()
                || apiKey.equals("sua_chave_aqui") || apiKey.equals("chave-nao-configurada");
    }

    /** Monta o texto com a situação real do estoque (totais calculados em Java/SQL, não pela IA). */
    String montarContexto() {
        List<Tecido> tecidos = tecidoService.listarTodos();
        if (tecidos.isEmpty()) {
            return "O estoque está vazio: nenhum tecido cadastrado.";
        }

        NumberFormat numero = NumberFormat.getNumberInstance(PT_BR);
        numero.setMinimumFractionDigits(2);
        numero.setMaximumFractionDigits(2);
        NumberFormat moeda = NumberFormat.getCurrencyInstance(PT_BR);

        StringBuilder sb = new StringBuilder();
        sb.append("RESUMO GERAL:\n");
        sb.append("- Tipos de tecidos cadastrados: ").append(tecidoService.totalTiposCadastrados()).append('\n');
        sb.append("- Total de metros em estoque: ").append(numero.format(tecidoService.totalMetrosEmEstoque())).append(" m\n");
        sb.append("- Valor total aproximado do estoque (quantidade x preço por metro): ")
                .append(moeda.format(tecidoService.valorTotalEstoque())).append('\n');
        sb.append("- Tecidos com estoque baixo (quantidade <= estoque mínimo): ")
                .append(tecidoService.quantidadeComEstoqueBaixo()).append("\n\n");

        sb.append("TECIDOS COM ESTOQUE BAIXO:\n");
        List<Tecido> baixos = tecidoService.listarEstoqueBaixo();
        if (baixos.isEmpty()) {
            sb.append("- Nenhum\n");
        }
        for (Tecido t : baixos) {
            sb.append("- ").append(limpar(t.getNome()))
                    .append(": ").append(numero.format(t.getQuantidade())).append(" m disponíveis (mínimo de ")
                    .append(numero.format(t.getEstoqueMinimo())).append(" m)\n");
        }

        sb.append("\nTOTAIS POR TIPO DE TECIDO:\n");
        Map<String, BigDecimal> metrosPorTipo = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        Map<String, BigDecimal> valorPorTipo = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Tecido t : tecidos) {
            String tipo = limpar(t.getTipo());
            metrosPorTipo.merge(tipo, t.getQuantidade(), BigDecimal::add);
            valorPorTipo.merge(tipo, t.getQuantidade().multiply(t.getPrecoPorMetro()), BigDecimal::add);
        }
        metrosPorTipo.forEach((tipo, metros) -> sb.append("- ").append(tipo).append(": ")
                .append(numero.format(metros)).append(" m, valor em estoque ")
                .append(moeda.format(valorPorTipo.get(tipo))).append('\n'));

        sb.append("\nLISTA COMPLETA DE TECIDOS:\n");
        for (Tecido t : tecidos) {
            sb.append("- ").append(limpar(t.getNome()))
                    .append(" | tipo: ").append(limpar(t.getTipo()))
                    .append(" | cor: ").append(limpar(t.getCor()))
                    .append(" | quantidade: ").append(numero.format(t.getQuantidade())).append(" m")
                    .append(" | preço por metro: ").append(moeda.format(t.getPrecoPorMetro()))
                    .append(" | estoque mínimo: ").append(numero.format(t.getEstoqueMinimo())).append(" m")
                    .append(" | situação: ").append(t.isEstoqueBaixo() ? "ESTOQUE BAIXO" : "estoque normal")
                    .append('\n');
        }
        return sb.toString();
    }

    /** Evita chaves { } nos textos (podem ser confundidas com variáveis de template). */
    private static String limpar(String texto) {
        if (texto == null || texto.isBlank()) {
            return "-";
        }
        return texto.replace('{', '(').replace('}', ')');
    }
}
