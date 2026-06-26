package com.example.bookcatalog.mapper;

import com.example.bookcatalog.dto.TagRequest;
import com.example.bookcatalog.dto.TagResponse;
import com.example.bookcatalog.entity.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TagMapper {

    @Mapping(target = "id", ignore = true)
    Tag toEntity(TagRequest request);

    TagResponse toResponse(Tag tag);

    @Mapping(target = "id", ignore = true)
    void updateEntity(TagRequest request, @MappingTarget Tag tag);
}
