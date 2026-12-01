package jreadify.domain;

import jreadify.plugin.ReadOnlyChapter;

import java.util.Objects;

public class Chapter implements ReadOnlyChapter {

    private String title;
    private String htmlContent;

    @Override
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String getHtmlContent() {
        return htmlContent;
    }

    public void setHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Chapter chapter)) return false;
        return Objects.equals(title, chapter.title) && Objects.equals(htmlContent, chapter.htmlContent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, htmlContent);
    }
}
