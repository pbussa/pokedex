package org.truelayer.pokedex.utils;

public class PokemonNotFoundException extends PokemonException {
    public PokemonNotFoundException(String name) {
        super("Pokemon not found: " + name);
    }
}
