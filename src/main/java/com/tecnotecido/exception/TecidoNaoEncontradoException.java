package com.tecnotecido.exception;

public class TecidoNaoEncontradoException extends RuntimeException {

    public TecidoNaoEncontradoException(Long id) {
        super("Tecido não encontrado (código " + id + "). Ele pode ter sido excluído.");
    }
}
