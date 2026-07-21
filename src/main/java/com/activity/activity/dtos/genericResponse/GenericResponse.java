package com.activity.activity.dtos.genericResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GenericResponse<T> {
    private List<T> results;
    private int totalResults;
    private Long total;
    private int pages;

    public static <T, K> GenericResponse<T> createResponse(List<T> r, Page<K> page){
        return new GenericResponse<>(r, page.getNumberOfElements(), page.getTotalElements(), page.getTotalPages());
    }

}
