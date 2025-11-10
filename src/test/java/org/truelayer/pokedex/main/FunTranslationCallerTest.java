package org.truelayer.pokedex.main;

import org.junit.Test;
import org.truelayer.pokedex.caller.FunTranslationsCaller;
import org.truelayer.pokedex.model.TranslateResponse;
import org.truelayer.pokedex.utils.TranslationNotFoundException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class FunTranslationCallerTest {

    @Test
    public void testFunTranslationCaller() throws Exception {
        FunTranslationsCaller funTranslationsCaller = new FunTranslationsCaller();
        TranslateResponse response = funTranslationsCaller.translate("It was created by a scientist after years of horrific gene splicing and DNA engineering experiments.", "yoda");
        assertEquals("Created by a scientist after years of horrific gene splicing and dna engineering experiments,  it was.", response.getContents().getTranslated());


        response = funTranslationsCaller.translate("It was created by a scientist after years of horrific gene splicing and DNA engineering experiments.", "shakespeare");
        assertEquals("'t wast did create by a scientist after years of horrific gene splicing and dna engineering experiments.", response.getContents().getTranslated());

    }

    @Test
    public void testFunTranslationCallerError() throws Exception {
        FunTranslationsCaller funTranslationsCaller = new FunTranslationsCaller();
        assertThrows(Exception.class, () -> funTranslationsCaller.translate(null, ""));

        assertThrows(TranslationNotFoundException.class, () -> funTranslationsCaller.translate("It was created by a scientist after years of horrific gene splicing and DNA engineering experiments.", "error"));

    }
}
