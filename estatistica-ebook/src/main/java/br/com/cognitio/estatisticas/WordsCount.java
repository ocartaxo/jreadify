package br.com.cognitio.estatisticas;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class WordsCount {

    private final Map<String, Integer> map = new TreeMap<>();

    public void addWord(String word) {
        map.merge(word, 1, Integer::sum);
    }

    public Set<Map.Entry<String, Integer>> entrySet() {
        return map.entrySet();
    }
}
