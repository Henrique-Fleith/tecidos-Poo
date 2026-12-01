package com.tecnotecido.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/** Mostra uma página de erro amigável (templates/error.html) nos erros mais comuns. */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(TecidoNaoEncontradoException.class)
    public ModelAndView tecidoNaoEncontrado(TecidoNaoEncontradoException ex) {
        return erro("Tecido não encontrado", ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({DataAccessException.class, TransactionException.class})
    public ModelAndView erroDeBanco(Exception ex) {
        log.error("Erro de acesso ao banco de dados", ex);
        return erro("Banco de dados indisponível",
                "Não foi possível acessar o banco de dados. Verifique se o MySQL está em execução "
                        + "e se o usuário e a senha estão corretos.",
                HttpStatus.SERVICE_UNAVAILABLE);
    }

    private ModelAndView erro(String titulo, String mensagem, HttpStatus status) {
        ModelAndView mv = new ModelAndView("error");
        mv.setStatus(status);
        mv.addObject("titulo", titulo);
        mv.addObject("mensagem", mensagem);
        return mv;
    }
}
