package jreadify.web.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "books")
public class BookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("chapterOrder ASC")
    private List<BookChapterEntity> chapters = new ArrayList<>();

    protected BookEntity() {
    }

    public BookEntity(String title) {
        this.title = title;
    }

    public void addChapter(int chapterOrder, String title, String markdownContent) {
        chapters.add(new BookChapterEntity(this, chapterOrder, title, markdownContent));
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public List<BookChapterEntity> getChapters() {
        return Collections.unmodifiableList(chapters);
    }
}
