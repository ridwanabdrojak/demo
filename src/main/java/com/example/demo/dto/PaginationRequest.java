package com.example.demo.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Data
public class PaginationRequest {

    @Min(value = 1, message = "Page must be at least 1")
    private Integer page = 1;

    @Min(value = 1, message = "Limit must be at least 1")
    private Integer limit = 10;

    public Integer getPage() {
        return page != null && page >= 1 ? page : 1;
    }

    public Integer getLimit() {
        return limit != null && limit > 0 ? limit : 10;
    }

    // Default sort by id (for Item and Inventory)
    public Pageable toPageable() {
        return PageRequest.of(getPage() - 1, getLimit(), Sort.by("id").ascending());
    }

    // Custom sort
    public Pageable toPageable(Sort sort) {
        return PageRequest.of(getPage() - 1, getLimit(), sort);
    }

    // No sort (unsorted)
    public Pageable toPageableUnsorted() {
        return PageRequest.of(getPage() - 1, getLimit());
    }
}