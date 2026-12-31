package com.example.booksapi.repository;

import com.example.booksapi.entity.BorrowRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecordEntity, Long> {

}