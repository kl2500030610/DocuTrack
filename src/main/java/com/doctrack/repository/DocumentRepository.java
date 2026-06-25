package com.doctrack.repository;

import java.util.List;
import models.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Integer> {
    List<Document> findByCreationTimestampBetween(long start, long end);
    List<Document> findByTitleContainingIgnoreCase(String keyword);
}
