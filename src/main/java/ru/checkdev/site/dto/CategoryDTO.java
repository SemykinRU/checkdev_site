package ru.checkdev.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDTO {
    private int id;
    private String name;
    private int total;
    private int topicsSize;
    private int position;
    private Long countInterview;
    private List<Integer> topicsIds;
    private Boolean interviewUnavailable;

    public CategoryDTO(int id, String name) {
        this(id, name, 0, 0, 0, 0L, new ArrayList<>(), false);
    }
}
