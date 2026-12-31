package com.example.booksapi.repository;

import com.example.booksapi.entity.AuthorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuthorRepository extends JpaRepository<AuthorEntity, Long> {

    // Fixes the N+1 problem: loads all authors and their books in a single SQL LEFT JOIN
    @Query("SELECT DISTINCT a FROM AuthorEntity a LEFT JOIN FETCH a.books ORDER BY a.id ASC")
    List<AuthorEntity> findAllWithBooks();
}