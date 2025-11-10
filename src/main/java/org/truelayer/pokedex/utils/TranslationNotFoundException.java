package org.truelayer.pokedex.utils;

public class TranslationNotFoundException extends PokemonException {
    public TranslationNotFoundException(String name) {
        super("Translation not found: " + name);
    }
}
