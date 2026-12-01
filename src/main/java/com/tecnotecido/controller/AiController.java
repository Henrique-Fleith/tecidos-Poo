package com.tecnotecido.controller;

import com.tecnotecido.exception.IaIndisponivelException;
import com.tecnotecido.service.AiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class AiController {

    private static final Logger log = LoggerFactory.getLogger(AiController.class);

    public record PerguntaRequest(String pergunta) {
    }

    public record RespostaIa(String resposta, String erro) {
    }

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/assistente")
    public String pagina() {
        return "assistente";
    }

    /** Recebe a pergunta (JSON), delega ao AiService e devolve a resposta (JSON). */
    @PostMapping("/assistente/perguntar")
    @ResponseBody
    public ResponseEntity<RespostaIa> perguntar(@RequestBody PerguntaRequest request) {
        try {
            String resposta = aiService.perguntar(request.pergunta());
            return ResponseEntity.ok(new RespostaIa(resposta, null));
        } catch (IllegalArgumentException e) {
            return erro(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (IaIndisponivelException e) {
            return erro(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        } catch (DataAccessException | TransactionException e) {
            log.error("Erro de banco ao montar o contexto da IA", e);
            return erro(HttpStatus.SERVICE_UNAVAILABLE,
                    "Não foi possível ler o estoque no banco de dados. Verifique se o MySQL está em execução.");
        } catch (RuntimeException e) {
            log.error("Erro inesperado no assistente", e);
            return erro(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro inesperado. Tente novamente.");
        }
    }

    private ResponseEntity<RespostaIa> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(new RespostaIa(null, mensagem));
    }
}
