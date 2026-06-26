package com.example.bookcatalog.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.bookcatalog.config.PageSerializationConfig;
import com.example.bookcatalog.dto.BookResponse;
import com.example.bookcatalog.entity.ReadingStatus;
import com.example.bookcatalog.exception.ResourceNotFoundException;
import com.example.bookcatalog.service.BookService;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookController.class)
@org.springframework.context.annotation.Import(PageSerializationConfig.class)
class BookControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    BookService bookService;

    @Test
    void searchReturnsBooks() throws Exception {
        when(bookService.search(eq("spring"), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Set.of(response()).stream().toList()));

        mockMvc.perform(get("/api/books/search").param("title", "spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Spring in Action"));
    }

    @Test
    void createRejectsMissingTitle() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn13\":\"9780134685991\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation error"));
    }

    @Test
    void notFoundReturnsProblemDetail() throws Exception {
        when(bookService.findById(404L)).thenThrow(new ResourceNotFoundException("Book", 404L));

        mockMvc.perform(get("/api/books/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"));
    }

    private BookResponse response() {
        return new BookResponse(1L, null, "9781617297571", "Spring in Action", null, null, null,
                null, "English", 520, null, Set.of(), Set.of(), Set.of(), 5, ReadingStatus.READING,
                null, null, null, null, false, true, true, null, null);
    }
}
