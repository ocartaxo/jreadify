package jreadify.web;

import jreadify.plugin.Plugins;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerIntegrationTest {

    private static final AtomicInteger GENERATED_EVENTS = new AtomicInteger();

    @TestConfiguration
    static class TestPluginConfig {

        @Bean
        @Primary
        Plugins testPlugins() {
            return new Plugins(
                    List.of(html -> html + "<!--web-plugin-active-->"),
                    List.of(ebook -> GENERATED_EVENTS.incrementAndGet())
            );
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListSeededBooksAndFetchBookDetails() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].title").value("Desbravando Orientação a Objetos e SOLID"));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.chapters", hasSize(3)))
                .andExpect(jsonPath("$.chapters[0].title").value("Para que serve OO?"));
    }

    @Test
    void shouldCreateBookAndValidateInvalidPayloadWithProblemDetail() throws Exception {
        String validJson = """
                {
                  "title": "Arquitetura Hexagonal na Prática",
                  "chapters": [
                    {
                      "chapterOrder": 1,
                      "title": "Portas e Adaptadores",
                      "markdownContent": "# Portas e Adaptadores\\n\\nIsolando o domínio."
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Arquitetura Hexagonal na Prática"))
                .andExpect(jsonPath("$.chapters", hasSize(1)));

        String invalidJson = """
                {
                  "title": "",
                  "chapters": []
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de validação"))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.chapters").exists());
    }

    @Test
    void shouldDownloadPdfEpubAndZippedHtmlWithPluginHooksActive() throws Exception {
        int initialEvents = GENERATED_EVENTS.get();

        // 1. PDF download
        MvcResult pdfResult = mockMvc.perform(get("/api/books/1/ebooks/pdf"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("desbravando-orientacao-a-objetos-e-solid.pdf")))
                .andReturn();

        byte[] pdfBytes = pdfResult.getResponse().getContentAsByteArray();
        assertTrue(pdfBytes.length > 200);
        assertEquals("%PDF-", new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII));

        // 2. EPUB download
        MvcResult epubResult = mockMvc.perform(get("/api/books/1/ebooks").param("format", "epub"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/epub+zip"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("desbravando-orientacao-a-objetos-e-solid.epub")))
                .andReturn();

        byte[] epubBytes = epubResult.getResponse().getContentAsByteArray();
        assertTrue(epubBytes.length > 200);
        assertEquals('P', (char) epubBytes[0]);
        assertEquals('K', (char) epubBytes[1]);

        // 3. HTML (.zip) download + verify AfterRenderPlugin marker inside zipped HTML!
        MvcResult htmlZipResult = mockMvc.perform(get("/api/books/1/ebooks/html"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/zip"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("desbravando-orientacao-a-objetos-e-solid-html.zip")))
                .andReturn();

        byte[] zipBytes = htmlZipResult.getResponse().getContentAsByteArray();
        List<String> zipEntries = new ArrayList<>();
        String firstChapterHtml = "";
        try (var zis = new ZipInputStream(new ByteArrayInputStream(zipBytes), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                zipEntries.add(entry.getName());
                if (firstChapterHtml.isEmpty()) {
                    firstChapterHtml = new String(zis.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
        }
        assertEquals(List.of("1_paraqueserveoo.html", "2_solid.html", "3_referencias.html"), zipEntries);
        assertTrue(firstChapterHtml.contains("<!--web-plugin-active-->"));
        assertEquals(initialEvents + 3, GENERATED_EVENTS.get());
    }

    @Test
    void shouldReturnProblemDetailOnNotFoundAndInvalidFormat() throws Exception {
        mockMvc.perform(get("/api/books/9999/ebooks/pdf"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Livro não encontrado"));

        mockMvc.perform(get("/api/books/1/ebooks/mobi"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Parâmetro inválido"));
    }

    @Test
    void shouldHandleConcurrentEbookGenerationsSafely() throws Exception {
        int concurrency = 6;
        var executor = Executors.newFixedThreadPool(concurrency);
        try {
            List<Callable<Integer>> tasks = new ArrayList<>();
            for (int i = 0; i < concurrency; i++) {
                String fmt = (i % 2 == 0) ? "pdf" : "epub";
                tasks.add(() -> mockMvc.perform(get("/api/books/1/ebooks/" + fmt))
                        .andReturn().getResponse().getStatus());
            }
            List<Future<Integer>> futures = executor.invokeAll(tasks);
            for (Future<Integer> future : futures) {
                assertEquals(200, future.get());
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
