package com.davidriascos.familias_api.custom.exception;

public class ProgenitorNoEncontradoException extends RuntimeException{

    public ProgenitorNoEncontradoException(Long id){
        super("Progenitor con ID: "+id+", No encontrado");
    }

}
