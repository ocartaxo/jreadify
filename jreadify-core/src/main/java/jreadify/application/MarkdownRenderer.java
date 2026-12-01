package jreadify.application;

import jreadify.domain.Chapter;

import java.util.List;
import java.util.ServiceLoader;
import java.util.function.UnaryOperator;

@FunctionalInterface
public interface MarkdownRenderer {

    List<Chapter> render(List<String> markdownContents, UnaryOperator<String> htmlTransformer);

    default List<Chapter> render(List<String> markdownContents) {
        return render(markdownContents, UnaryOperator.identity());
    }

    static MarkdownRenderer create() {
        return ServiceLoader.load(MarkdownRenderer.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Nenhuma implementação de MarkdownRenderer encontrada via ServiceLoader"));
    }
}
