package com.example.bookcatalog.mapper;

import com.example.bookcatalog.dto.AuthorRequest;
import com.example.bookcatalog.dto.AuthorResponse;
import com.example.bookcatalog.entity.Author;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AuthorMapper {

    @Mapping(target = "id", ignore = true)
    Author toEntity(AuthorRequest request);

    AuthorResponse toResponse(Author author);

    @Mapping(target = "id", ignore = true)
    void updateEntity(AuthorRequest request, @MappingTarget Author author);
}
