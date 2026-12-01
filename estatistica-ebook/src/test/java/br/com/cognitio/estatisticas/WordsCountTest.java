package br.com.cognitio.estatisticas;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WordsCountTest {

    @Test
    void shouldIterateSortedCountsAndAggregateOccurrences() {
        WordsCount wordsCount = new WordsCount();
        wordsCount.addWord("SOLID");
        wordsCount.addWord("JAVA");
        wordsCount.addWord("SOLID");
        wordsCount.addWord("ARQUITETURA");

        List<WordsCount.Count> items = new ArrayList<>();
        for (WordsCount.Count count : wordsCount) {
            items.add(count);
        }

        assertEquals(List.of(
                new WordsCount.Count("ARQUITETURA", 1),
                new WordsCount.Count("JAVA", 1),
                new WordsCount.Count("SOLID", 2)
        ), items);
    }

    @Test
    void shouldForbidMutationViaIteratorRemoveAndHideEntrySet() {
        WordsCount wordsCount = new WordsCount();
        wordsCount.addWord("IMUTAVEL");

        Iterator<WordsCount.Count> iterator = wordsCount.iterator();
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove);

        boolean exposesEntrySet = Arrays.stream(WordsCount.class.getDeclaredMethods())
                .map(Method::getName)
                .anyMatch("entrySet"::equals);
        assertFalse(exposesEntrySet);
    }
}
