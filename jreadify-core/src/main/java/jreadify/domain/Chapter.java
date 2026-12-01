package jreadify.domain;

import java.util.Objects;

public record Chapter(String title, String htmlContent) {

    public Chapter {
        title = Objects.requireNonNullElse(title, "");
        htmlContent = Objects.requireNonNullElse(htmlContent, "");
    }
}
