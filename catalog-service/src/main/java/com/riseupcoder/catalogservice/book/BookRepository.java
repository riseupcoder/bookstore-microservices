package com.riseupcoder.catalogservice.book;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("SELECT DISTINCT b FROM Book b LEFT JOIN FETCH b.authors WHERE b.id IN :bookIds")
    List<Book> findAllWithAuthorsByIdIn(@Param("bookIds") Collection<Long> bookIds);

    @Query("SELECT DISTINCT b FROM Book b LEFT JOIN FETCH b.categories WHERE b.id IN :bookIds")
    List<Book> findAllWithCategoriesByIdIn(@Param("bookIds") Collection<Long> bookIds);
}
