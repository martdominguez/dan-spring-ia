package com.example.bookcatalog.service;

import com.example.bookcatalog.dto.PublisherRequest;
import com.example.bookcatalog.dto.PublisherResponse;
import com.example.bookcatalog.entity.Publisher;
import com.example.bookcatalog.exception.ResourceNotFoundException;
import com.example.bookcatalog.mapper.PublisherMapper;
import com.example.bookcatalog.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PublisherService {

    private final PublisherRepository publisherRepository;
    private final PublisherMapper publisherMapper;

    @Transactional(readOnly = true)
    public Page<PublisherResponse> findAll(Pageable pageable) {
        return publisherRepository.findAll(pageable).map(publisherMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public PublisherResponse findById(Long id) {
        return publisherMapper.toResponse(getPublisher(id));
    }

    @Transactional
    public PublisherResponse create(PublisherRequest request) {
        return publisherMapper.toResponse(publisherRepository.save(publisherMapper.toEntity(request)));
    }

    @Transactional
    public PublisherResponse update(Long id, PublisherRequest request) {
        Publisher publisher = getPublisher(id);
        publisherMapper.updateEntity(request, publisher);
        return publisherMapper.toResponse(publisher);
    }

    @Transactional
    public void delete(Long id) {
        publisherRepository.delete(getPublisher(id));
    }

    Publisher getPublisher(Long id) {
        return publisherRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Publisher", id));
    }
}
