package com.netflix.clone.com.netflix.clone.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class VideoRequest {
@NotBlank(message = "Title is required")
    private String title;

@Size(max = 4000,message = "Description must not be exceed 4000 Characters")
    private String  description;

private Integer year;
private String ratings;
private Integer duration;
private String src;
private String poster;
private boolean published;
private List<String> categories;

}
