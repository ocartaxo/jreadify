package br.com.cognitio.estatisticas;

import jreadify.plugin.AfterGeneratePlugin;
import jreadify.plugin.ReadOnlyChapter;
import jreadify.plugin.ReadOnlyEbook;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.text.Normalizer;

public class StatisticsCalculator implements AfterGeneratePlugin {

    @Override
    public void afterGenerate(ReadOnlyEbook ebook) {
        WordsCount wordsCount = new WordsCount();

        for (ReadOnlyChapter chapter : ebook.chapters()) {
            String[] words = normalizeText(chapter.getHtmlContent()).trim().split("\\s+");

            for (final String word : words) {
                if (!word.isBlank()) {
                    wordsCount.addWord(word.toUpperCase());
                }
            }
        }

        for (var count : wordsCount.entrySet()) {
            String word = count.getKey();
            Integer freq = count.getValue();
            System.out.println(word + ": " + freq);
        }
    }

    private String normalizeText(String html) {
        Document doc = Jsoup.parse(html != null ? html : "");
        String chapterText = doc.body().text();
        String chapterTextWithoutPunc = chapterText.replaceAll("\\p{Punct}", " ");
        return Normalizer
                .normalize(chapterTextWithoutPunc, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "");
    }
}
