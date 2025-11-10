package org.truelayer.pokedex.main;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.jetty.server.Handler;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.truelayer.pokedex.caller.FunTranslationsCaller;
import org.truelayer.pokedex.caller.PokeApiCaller;
import org.truelayer.pokedex.entrypoint.restapi.handler.TranslationHandler;
import org.truelayer.pokedex.model.Pokemon;
import org.truelayer.pokedex.model.PokemonResponse;
import org.truelayer.pokedex.model.TranslateResponse;
import org.truelayer.pokedex.util.TestHttpServer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TranslationApiActualTest {
    private static final String BASE_URL = "http://localhost:8011";
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // call the actual PokeApiCaller which calls the real PokeAPI
    private static class ActualPokeApiCaller extends PokeApiCaller {
        @Override
        public PokemonResponse getPokemonByName(String name) throws Exception {
            return super.getPokemonByName(name);
        }
    }

    // call the actual FunTranslationsCaller which calls the real Fun Translations API
    private static class ActualFunTranslationsCaller extends FunTranslationsCaller {
        @Override
        public TranslateResponse translate(String text, String translator) throws Exception {
            return super.translate(text, translator);
        }
    }


    @BeforeAll
    static void setUp() throws Exception {
        Map<String, Handler> handlers = new HashMap<>();
        handlers.put("/pokemon/translated/*", new TranslationHandler(
                new ActualPokeApiCaller(),
                new ActualFunTranslationsCaller()
        ));
        TestHttpServer.start(handlers);
    }

    @AfterAll
    static void tearDown() throws Exception {
        TestHttpServer.stop();
    }

    @Test
    void testNormalPokemonTranslation() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(BASE_URL + "/pokemon/translated/mewtwo"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        Pokemon pokemon = objectMapper.readValue(response.body(), Pokemon.class);

        assertEquals(200, response.statusCode());
        assertEquals("mewtwo", pokemon.getName());
        assertEquals("rare", pokemon.getHabitat());
        assertTrue(pokemon.isLegendary());

        boolean isTranslated = pokemon.isTranslated();

        if (isTranslated) {
            assertEquals("Created by a scientist after years of horrific gene splicing and dna engineering experiments,  it was.",
                    pokemon.getDescription());
        } else {
            assertEquals("It was created by a scientist after years of horrific gene splicing and DNA engineering experiments.",
                    pokemon.getDescription());
        }

    }

    @Test
    void testEmptyPokemonName() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(BASE_URL + "/pokemon/translated/"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Missing pokemon name"));
    }

    @Test
    void testPokeApiError() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(BASE_URL + "/pokemon/translated/error"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("not found"));

    }
}