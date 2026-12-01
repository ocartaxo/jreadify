package jreadify.application;

import jreadify.domain.Chapter;

import java.util.List;

@FunctionalInterface
public interface MarkdownRenderer {

    List<Chapter> render(List<String> markdownContents);
}
