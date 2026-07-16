package com.davidriascos.familias_api.custom.exception;

public class DescendienteNoEncontradoException extends RuntimeException {
    public DescendienteNoEncontradoException(Long id) {
        super("Descendiente con ID: " + id + ", no encontrado");
    }
}