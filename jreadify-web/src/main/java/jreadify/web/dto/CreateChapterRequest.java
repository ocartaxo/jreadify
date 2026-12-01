package jreadify.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateChapterRequest(
        @Positive(message = "A ordem do capítulo deve ser positiva")
        int chapterOrder,

        @NotBlank(message = "O título do capítulo é obrigatório")
        String title,

        @NotBlank(message = "O conteúdo Markdown do capítulo é obrigatório")
        String markdownContent
) {
}
