package com.example.bookcatalog.repository;

import com.example.bookcatalog.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {
}
