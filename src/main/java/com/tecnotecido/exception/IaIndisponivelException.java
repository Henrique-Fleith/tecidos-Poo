package com.tecnotecido.exception;

/** Falha ao usar o assistente de IA (sem chave, sem internet, API fora do ar etc.). */
public class IaIndisponivelException extends RuntimeException {

    public IaIndisponivelException(String mensagem) {
        super(mensagem);
    }

    public IaIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
