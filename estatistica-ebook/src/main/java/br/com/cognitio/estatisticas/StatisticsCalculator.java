package br.com.cognitio.estatisticas;

import jreadify.domain.Chapter;
import jreadify.domain.Ebook;
import jreadify.plugin.AfterGeneratePlugin;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.text.Normalizer;

public class StatisticsCalculator implements AfterGeneratePlugin {

    @Override
    public void afterGenerate(Ebook ebook) {
        WordsCount wordsCount = new WordsCount();

        for (Chapter chapter : ebook.chapters()) {
            String[] words = normalizeText(chapter.htmlContent()).trim().split("\\s+");

            for (final String word : words) {
                if (!word.isBlank()) {
                    wordsCount.addWord(word.toUpperCase());
                }
            }
        }

        for (WordsCount.Count count : wordsCount) {
            System.out.println(count.word() + ": " + count.occurrences());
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
