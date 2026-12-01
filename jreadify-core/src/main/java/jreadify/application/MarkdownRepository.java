package jreadify.application;

import java.util.List;

@FunctionalInterface
public interface MarkdownRepository {

    List<String> getMarkdownContents();
}
