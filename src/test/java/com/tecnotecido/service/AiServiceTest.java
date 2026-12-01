package com.tecnotecido.service;

import com.tecnotecido.exception.IaIndisponivelException;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

/** Valida as regras que acontecem ANTES de chamar o Gemini (pergunta vazia e chave ausente). */
class AiServiceTest {

    private final ChatClient chatClient = mock(ChatClient.class);
    private final TecidoService tecidoService = mock(TecidoService.class);

    @Test
    void perguntaVaziaLancaErro() {
        AiService service = new AiService(chatClient, tecidoService, "uma-chave-qualquer");
        assertThrows(IllegalArgumentException.class, () -> service.perguntar("   "));
        assertThrows(IllegalArgumentException.class, () -> service.perguntar(null));
    }

    @Test
    void semChaveDaApiLancaErroAmigavel() {
        AiService service = new AiService(chatClient, tecidoService, "");
        assertThrows(IaIndisponivelException.class, () -> service.perguntar("Quais tecidos estão acabando?"));
    }

    @Test
    void chaveDeExemploTambemContaComoNaoConfigurada() {
        AiService service = new AiService(chatClient, tecidoService, "sua_chave_aqui");
        assertThrows(IaIndisponivelException.class, () -> service.perguntar("Resumo do estoque"));
    }
}
