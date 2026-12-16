package br.com.commerce.exception;

public class EmailDuplicadoException extends PersistenciaException {

    public EmailDuplicadoException() {
        super("Este e-mail já está cadastrado.");
    }
}
