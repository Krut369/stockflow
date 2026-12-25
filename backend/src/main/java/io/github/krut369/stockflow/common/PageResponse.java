package io.github.krut369.stockflow.common;

import java.util.List;
import org.springframework.data.domain.Page;

/** A stable JSON shape for paged results, independent of Spring Data's internals. */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
