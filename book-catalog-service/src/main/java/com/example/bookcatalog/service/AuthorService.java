package com.example.bookcatalog.service;

import com.example.bookcatalog.dto.AuthorRequest;
import com.example.bookcatalog.dto.AuthorResponse;
import com.example.bookcatalog.entity.Author;
import com.example.bookcatalog.exception.ResourceNotFoundException;
import com.example.bookcatalog.mapper.AuthorMapper;
import com.example.bookcatalog.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;

    @Transactional(readOnly = true)
    public Page<AuthorResponse> findAll(Pageable pageable) {
        return authorRepository.findAll(pageable).map(authorMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public AuthorResponse findById(Long id) {
        return authorMapper.toResponse(getAuthor(id));
    }

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        return authorMapper.toResponse(authorRepository.save(authorMapper.toEntity(request)));
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = getAuthor(id);
        authorMapper.updateEntity(request, author);
        return authorMapper.toResponse(author);
    }

    @Transactional
    public void delete(Long id) {
        Author author = getAuthor(id);
        authorRepository.delete(author);
    }

    Author getAuthor(Long id) {
        return authorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Author", id));
    }
}
