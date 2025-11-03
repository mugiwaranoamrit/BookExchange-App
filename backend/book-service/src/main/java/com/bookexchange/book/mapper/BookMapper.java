package com.bookexchange.book.mapper;

import com.bookexchange.book.dto.BookResponse;
import com.bookexchange.book.dto.UpdateBookRequest;
import com.bookexchange.book.model.Book;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface BookMapper {

    // Manual, explicit mapping so we never return a DTO full of nulls again.
    default BookResponse toResponse(Book book) {
        if (book == null) return null;

        String coverUrl = null;
        String coverPath = book.getCoverPath();
        if (coverPath != null && !coverPath.isBlank()) {
            coverUrl = "/media/" + coverPath.replace("\\", "/");
        }
        String condition = book.getCondition();

        return new BookResponse(
                book.getId(),
                book.getOwnerId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                condition,
                book.getValue(),
                book.getDescription(),
                coverUrl
        );
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(@MappingTarget Book entity, UpdateBookRequest dto);
}
