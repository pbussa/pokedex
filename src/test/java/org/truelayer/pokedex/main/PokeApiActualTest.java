package org.truelayer.pokedex.main;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.jetty.server.Handler;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.truelayer.pokedex.caller.PokeApiCaller;
import org.truelayer.pokedex.entrypoint.restapi.handler.PokemonHandler;
import org.truelayer.pokedex.model.Pokemon;
import org.truelayer.pokedex.model.PokemonResponse;
import org.truelayer.pokedex.util.TestHttpServer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PokeApiActualTest {
    private static final String BASE_URL = "http://localhost:8011";
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // call the actual PokeApiCaller which calls the real PokeAPI
    private static class ActualCaller extends PokeApiCaller {
        @Override
        public PokemonResponse getPokemonByName(String name) throws Exception {
            return super.getPokemonByName(name);
        }
    }

    @BeforeAll
    static void setUp() throws Exception {
        Map<String, Handler> handlers = new HashMap<>();
        handlers.put("/pokemon/*", new PokemonHandler(new ActualCaller()));
        TestHttpServer.start(handlers);
    }

    @AfterAll
    static void tearDown() throws Exception {
        TestHttpServer.stop();
    }


    @Test
    void testMissingName() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(BASE_URL + "/pokemon/"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Missing pokemon name"));
    }

    @Test
    void testNotFoundError() throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(BASE_URL + "/pokemon/nonexistent"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("not found"));

    }

    @Test
    void testActualResponse() throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(BASE_URL + "/pokemon/mewtwo"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        Pokemon pokemon = objectMapper.readValue(response.body(), Pokemon.class);

        assertEquals(200, response.statusCode());
        assertEquals("mewtwo", pokemon.getName());
        assertEquals("It was created by a scientist after years of horrific gene splicing and DNA engineering experiments.",
                pokemon.getDescription());
        assertEquals("rare", pokemon.getHabitat());
        assertTrue(pokemon.isLegendary());
    }


}