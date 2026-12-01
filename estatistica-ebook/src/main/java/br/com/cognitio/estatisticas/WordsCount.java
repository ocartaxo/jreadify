package br.com.cognitio.estatisticas;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public class WordsCount implements Iterable<WordsCount.Count> {

    public record Count(String word, int occurrences) {
        public Count {
            Objects.requireNonNull(word, "Palavra não pode ser nula");
            if (occurrences < 0) {
                throw new IllegalArgumentException("Quantidade não pode ser negativa: " + occurrences);
            }
        }
    }

    private final Map<String, Integer> map = new TreeMap<>();

    public void addWord(String word) {
        Objects.requireNonNull(word, "Palavra não pode ser nula");
        map.merge(word, 1, Integer::sum);
    }

    @Override
    public Iterator<Count> iterator() {
        Iterator<Map.Entry<String, Integer>> internalIterator = map.entrySet().iterator();
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return internalIterator.hasNext();
            }

            @Override
            public Count next() {
                Map.Entry<String, Integer> entry = internalIterator.next();
                return new Count(entry.getKey(), entry.getValue());
            }
        };
    }
}
