package com.tecnotecido.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configuração do ChatClient do Spring AI (conectado ao Google Gemini pelo starter). */
@Configuration
public class AiConfig {

    private static final String INSTRUCOES = """
            Você é o assistente do sistema TecnoTecido, que controla o estoque de tecidos de uma loja.
            Regras obrigatórias:
            1. Responda sempre em português do Brasil, de forma clara, curta e objetiva.
            2. Use EXCLUSIVAMENTE as informações do bloco DADOS DO ESTOQUE enviado junto com a pergunta.
            3. NUNCA invente tecidos, quantidades, preços, cores ou valores.
            4. Se os dados não forem suficientes para responder, diga isso claramente ao usuário.
            5. Totais, totais por tipo e valores em reais já foram calculados pelo sistema. Use-os como estão.
            6. Se a pergunta não for sobre o estoque de tecidos, explique educadamente que você só responde sobre o estoque.
            7. Não use markdown, exceto negrito com dois asteriscos. Para listas, escreva um item por linha começando com hífen.
            """;

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.defaultSystem(INSTRUCOES).build();
    }
}
