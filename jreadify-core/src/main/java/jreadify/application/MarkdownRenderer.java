package jreadify.application;

import jreadify.domain.Chapter;
import jreadify.md.MD2HtmlRender;
import jreadify.plugin.Plugins;

import java.util.List;

@FunctionalInterface
public interface MarkdownRenderer {

    List<Chapter> render(List<String> markdownContents);

    static MarkdownRenderer create(Plugins plugins) {
        return new MD2HtmlRender(plugins);
    }
}
