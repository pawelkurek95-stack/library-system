package com.pawel.library.repository;
import java.util.List;

import com.pawel.library.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Integer> {
    boolean existsByBorrowedById(Integer userId);

    List<Book> findByBorrowedById(Integer userId);
}