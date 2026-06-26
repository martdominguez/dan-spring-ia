package com.example.bookcatalog.service;

import com.example.bookcatalog.dto.TagRequest;
import com.example.bookcatalog.dto.TagResponse;
import com.example.bookcatalog.entity.Tag;
import com.example.bookcatalog.exception.ResourceNotFoundException;
import com.example.bookcatalog.mapper.TagMapper;
import com.example.bookcatalog.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;
    private final TagMapper tagMapper;

    @Transactional(readOnly = true)
    public Page<TagResponse> findAll(Pageable pageable) {
        return tagRepository.findAll(pageable).map(tagMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TagResponse findById(Long id) {
        return tagMapper.toResponse(getTag(id));
    }

    @Transactional
    public TagResponse create(TagRequest request) {
        return tagMapper.toResponse(tagRepository.save(tagMapper.toEntity(request)));
    }

    @Transactional
    public TagResponse update(Long id, TagRequest request) {
        Tag tag = getTag(id);
        tagMapper.updateEntity(request, tag);
        return tagMapper.toResponse(tag);
    }

    @Transactional
    public void delete(Long id) {
        tagRepository.delete(getTag(id));
    }

    Tag getTag(Long id) {
        return tagRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tag", id));
    }
}
