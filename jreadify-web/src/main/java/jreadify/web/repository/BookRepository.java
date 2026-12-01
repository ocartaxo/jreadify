package jreadify.web.repository;

import jreadify.web.domain.BookEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookRepository extends JpaRepository<BookEntity, Long> {

    @EntityGraph(attributePaths = "chapters")
    Optional<BookEntity> findWithChaptersById(Long id);
}
