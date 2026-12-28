package com.netflix.clone.com.netflix.clone.Service;

import com.netflix.clone.com.netflix.clone.dto.request.VideoRequest;
import com.netflix.clone.com.netflix.clone.dto.response.MessageResponse;
import com.netflix.clone.com.netflix.clone.dto.response.PageResponse;
import com.netflix.clone.com.netflix.clone.dto.response.VideoResponse;
import com.netflix.clone.com.netflix.clone.dto.response.VideoStatsResponse;
import jakarta.validation.Valid;

import java.util.List;

public interface VideoService {
    MessageResponse createVideoByAdmin(@Valid VideoRequest videoRequest);

    PageResponse<VideoResponse> getAllAdminVideo(int page, int size, String search);

    MessageResponse updateVideoByAdmin(Long id, @Valid VideoRequest videoRequest);

    MessageResponse deleteVideoByAdmin(Long id);

    MessageResponse toggleVideoPublishByAdmin(Long id, boolean status);

    VideoStatsResponse getAdminStats();

    PageResponse<VideoResponse> getPublishedVideo(int page, int size, String search, String email);

    List<VideoResponse> getFeaturedVideos();
}
