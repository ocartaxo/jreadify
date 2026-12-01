package jreadify.domain.builder;

import jreadify.domain.Chapter;

public class ChapterBuilder {

    private String title = "";
    private String htmlContent = "";

    public ChapterBuilder withTitle(String title) {
        this.title = title;
        return this;
    }

    public ChapterBuilder withHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
        return this;
    }

    public Chapter build() {
        return new Chapter(title, htmlContent);
    }
}
