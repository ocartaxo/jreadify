package jreadify.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateBookRequest(
        @NotBlank(message = "O título do livro é obrigatório")
        String title,

        @NotEmpty(message = "O livro deve possuir ao menos um capítulo")
        @Valid
        List<CreateChapterRequest> chapters
) {
}
