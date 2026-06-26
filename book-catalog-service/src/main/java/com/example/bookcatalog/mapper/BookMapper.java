package com.example.bookcatalog.mapper;

import com.example.bookcatalog.dto.BookResponse;
import com.example.bookcatalog.entity.Book;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BookMapper {

    BookResponse toResponse(Book book);
}
