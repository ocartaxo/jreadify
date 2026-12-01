package jreadify.web.dto;

import java.util.List;

public record BookDetailResponse(Long id, String title, List<ChapterResponse> chapters) {

    public BookDetailResponse {
        chapters = List.copyOf(chapters);
    }
}
