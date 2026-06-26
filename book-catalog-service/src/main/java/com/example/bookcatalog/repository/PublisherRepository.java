package com.example.bookcatalog.repository;

import com.example.bookcatalog.entity.Publisher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PublisherRepository extends JpaRepository<Publisher, Long> {
}
