package com.example.bookcatalog.mapper;

import com.example.bookcatalog.dto.PublisherRequest;
import com.example.bookcatalog.dto.PublisherResponse;
import com.example.bookcatalog.entity.Publisher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PublisherMapper {

    @Mapping(target = "id", ignore = true)
    Publisher toEntity(PublisherRequest request);

    PublisherResponse toResponse(Publisher publisher);

    @Mapping(target = "id", ignore = true)
    void updateEntity(PublisherRequest request, @MappingTarget Publisher publisher);
}
