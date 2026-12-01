package br.com.paradizo.tema;

import jreadify.plugin.Plugins;
import org.junit.jupiter.api.Test;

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
    void shouldBeDiscoverableAndInvokedViaCoreServiceLoaderOnModulePath() {
        Plugins plugins = Plugins.loadFromClasspath();
        String styledHtml = plugins.rendered("<h1>Teste JPMS</h1>");

        assertTrue(styledHtml.contains("border-bottom: 1px dashed black;"));
    }
}
