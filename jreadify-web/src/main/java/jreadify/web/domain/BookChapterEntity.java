package jreadify.web.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "book_chapters")
public class BookChapterEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private BookEntity book;

    @Column(name = "chapter_order", nullable = false)
    private int chapterOrder;

    @Column(nullable = false)
    private String title;

    @Column(name = "markdown_content", nullable = false, columnDefinition = "TEXT")
    private String markdownContent;

    protected BookChapterEntity() {
    }

    BookChapterEntity(BookEntity book, int chapterOrder, String title, String markdownContent) {
        this.book = book;
        this.chapterOrder = chapterOrder;
        this.title = title;
        this.markdownContent = markdownContent;
    }

    public Long getId() {
        return id;
    }

    public int getChapterOrder() {
        return chapterOrder;
    }

    public String getTitle() {
        return title;
    }

    public String getMarkdownContent() {
        return markdownContent;
    }
}
