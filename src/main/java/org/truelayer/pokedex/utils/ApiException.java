package org.truelayer.pokedex.utils;

public class ApiException extends PokemonException {
    public ApiException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}
