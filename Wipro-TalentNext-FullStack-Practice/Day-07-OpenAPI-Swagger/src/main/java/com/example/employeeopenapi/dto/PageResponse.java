package com.example.employeeopenapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "A page of employee results plus navigation and sort metadata")
public record PageResponse<T>(
        @Schema(description = "Employees on this page") List<T> content,
        @Schema(description = "Zero-based page index", example = "0") int page,
        @Schema(description = "Requested page size", example = "10") int size,
        @Schema(description = "Total matching employees", example = "35") long totalElements,
        @Schema(description = "Number of available pages", example = "4") int totalPages,
        @Schema(description = "True when this is the first page") boolean first,
        @Schema(description = "True when this is the last page") boolean last,
        @Schema(description = "Sort field", example = "name") String sortBy,
        @Schema(description = "Sort direction", example = "asc") String direction) {
}
