package com.netflix.clone.com.netflix.clone.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="videos")
@Getter
@Setter

public class Video {
@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

@Column(nullable = false)
private String title;

@Column(length = 4000)

private String description;

private Integer year;
private String  ratings;
private Integer duration;

@Column(name = "src")
@JsonIgnore
private String SrcUuid;

@Column(name="poster")
@JsonIgnore
private String posterUuid;

@Column(nullable = false)
private boolean published=false;

@ElementCollection(fetch = FetchType.EAGER)
@CollectionTable(name = "video_categories",joinColumns = @JoinColumn(name = "video_id"))
private List<String> categories=new ArrayList<>();

@UpdateTimestamp
@Column(name = "updated_at",nullable = false)
    private Instant updatedAt;

@CreationTimestamp
@Column(name = "created_at",nullable = false,updatable = false)
private Instant createdAt;

@Transient
    @JsonProperty("isInWatchList")
    private Boolean isInWatchList;

@JsonProperty("src")
    public String getSrc(){
    if(SrcUuid !=null &&!SrcUuid.isEmpty()){
        String baseUrl= ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        return baseUrl+"api/files/video/"+SrcUuid;
    }
    return null;
}

@JsonProperty("poster")
    public String getPoster(){
    if(posterUuid !=null && !posterUuid.isEmpty()){
        String baseUrl= ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        return baseUrl+"api/files/image/"+posterUuid;
    }
    return null;
}
}
