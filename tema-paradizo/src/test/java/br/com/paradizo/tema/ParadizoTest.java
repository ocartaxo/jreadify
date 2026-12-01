package br.com.paradizo.tema;

import jreadify.plugin.AfterRenderPlugin;
import org.junit.jupiter.api.Test;

import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ParadizoTest {

    @Test
    void shouldInjectThemeCssIntoHtmlHead() {
        Paradizo paradizo = new Paradizo();
        String styledHtml = paradizo.afterRender("<h1>Capítulo 1</h1><p>Texto</p>");

        assertTrue(styledHtml.contains("<style>"));
        assertTrue(styledHtml.contains("border-bottom: 1px dashed black;"));
        assertTrue(styledHtml.contains("Capítulo 1"));
    }

    @Test
    void shouldBeDiscoverableViaServiceLoader() {
        boolean found = ServiceLoader.load(AfterRenderPlugin.class)
                .stream()
                .map(ServiceLoader.Provider::type)
                .anyMatch(Paradizo.class::equals);

        assertTrue(found);
    }
}
