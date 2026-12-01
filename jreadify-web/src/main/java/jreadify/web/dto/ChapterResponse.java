package jreadify.web.dto;

public record ChapterResponse(Long id, int chapterOrder, String title, String markdownContent) {
}
