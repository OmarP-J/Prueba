package com.oriontek.clientes.exception;

public class BusinessRuleException extends RuntimeException {

    /** Campo del formulario que provocó el conflicto (puede ser null). */
    private final String campo;

    public BusinessRuleException(String message) {
        this(message, null);
    }

    public BusinessRuleException(String message, String campo) {
        super(message);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
