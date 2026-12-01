package br.com.ingrid.processos.exception;

/** Exceção unchecked (herda de RuntimeException): o compilador não obriga a tratar. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
