package com.netflix.clone.com.netflix.clone.ServiceImpl;

import com.netflix.clone.com.netflix.clone.Entity.Video;
import com.netflix.clone.com.netflix.clone.Service.VideoService;
import com.netflix.clone.com.netflix.clone.Util.PaginationUtil;
import com.netflix.clone.com.netflix.clone.Util.ServiceUtil;
import com.netflix.clone.com.netflix.clone.dao.UserRepository;
import com.netflix.clone.com.netflix.clone.dao.VideoRepository;
import com.netflix.clone.com.netflix.clone.dto.request.VideoRequest;
import com.netflix.clone.com.netflix.clone.dto.response.MessageResponse;
import com.netflix.clone.com.netflix.clone.dto.response.PageResponse;
import com.netflix.clone.com.netflix.clone.dto.response.VideoResponse;
import com.netflix.clone.com.netflix.clone.dto.response.VideoStatsResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Set;

@Service
public class VideoServiceImpl implements VideoService {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ServiceUtil serviceUtil;

    @Override
    public MessageResponse createVideoByAdmin(VideoRequest videoRequest) {
        Video  video = new Video();
        video.setTitle(videoRequest.getTitle());
        video.setDescription(videoRequest.getDescription());
        video.setYear(videoRequest.getYear());
        video.setRatings(videoRequest.getRatings());
        video.setDuration(videoRequest.getDuration());
         video.setSrcUuid(videoRequest.getSrc());
         video.setPosterUuid(videoRequest.getPoster());
         video.setPublished(videoRequest.isPublished());
         video.setCategories(videoRequest.getCategories()!=null ? videoRequest.getCategories() : List.of());
         videoRepository.save(video);
         return new MessageResponse("video created successfully.");
    }

    @Override
    public PageResponse<VideoResponse> getAllAdminVideo(int page, int size, String search) {
       Pageable pageable = PaginationUtil.createPageRequest(page,size,"id");
        Page<Video> videoPage;

     if(search !=null && !search.trim().isEmpty()){
        videoPage = videoRepository.searchVideos(search.trim(),pageable);
     }else{
         videoPage = videoRepository.findAll(pageable);
     }
     return PaginationUtil.toPageResponse(videoPage,VideoResponse::fromEntity);
    }

    @Override
    public MessageResponse updateVideoByAdmin(Long id, VideoRequest videoRequest) {
        Video video =new Video();
        video.setId(id);
        video.setTitle(videoRequest.getTitle());
        video.setDescription(videoRequest.getDescription());
        video.setYear(videoRequest.getYear());
        video.setRatings(videoRequest.getRatings());
        video.setDuration(videoRequest.getDuration());
        video.setSrcUuid(videoRequest.getSrc());
        video.setPosterUuid(videoRequest.getPoster());
        video.setCategories(videoRequest.getCategories()!=null ? videoRequest.getCategories():List.of());

        videoRepository.save(video);
        return new MessageResponse("video updated successfully.");
    }

    @Override
    public MessageResponse deleteVideoByAdmin(Long id) {
        if(!videoRepository.existsById(id)){
            throw new IllegalArgumentException("video not found: "+id);
        }
        videoRepository.deleteById(id);
        return new MessageResponse("video deleted successfully.");
    }

    @Override
    public MessageResponse toggleVideoPublishByAdmin(Long id, boolean status) {
        Video video =serviceUtil.getVideoByIdOrException(id);
        video.setPublished(status);
        videoRepository.save(video);
        return new MessageResponse("video publish status updated successfully");
    }

    @Override
    public VideoStatsResponse getAdminStats() {
        long totalVideo = videoRepository.count();
        long publishedVideos = videoRepository.countPublished();
        long totalDuration =videoRepository.getTotalDuration();
        return new VideoStatsResponse(totalVideo,publishedVideos,totalDuration);
    }

    @Override
    public PageResponse<VideoResponse> getPublishedVideo(int page, int size, String search, String email) {
        Pageable pageable=PaginationUtil.createPageRequest(page,size,"id");
        Page<Video> videoPage;

        if(search != null && !search.trim().isEmpty()){
            videoPage =videoRepository.searchPublishedVideo(search.trim(),pageable);
        }else{
            videoPage =videoRepository.findPublishedVideo(pageable);
        }

        List<Video> videos =videoPage.getContent();

        Set<Long>watchListId=Set.of();

        if(!videos.isEmpty()){
            try{
                List<Long> videosId = videos.stream().map(Video::getId).toList();
                watchListId = userRepository.findWatchListId(email, videosId);
            } catch (Exception e) {
                watchListId = Set.of();
            }
        }

        Set<Long> finalWatchListIds = watchListId;
        videos.forEach(video -> video.setIsInWatchList(finalWatchListIds.contains(video.getId())));

        List<VideoResponse> videoResponses =videos.stream().map(VideoResponse::fromEntity).toList();
        return PaginationUtil.toPageResponse(videoPage,videoResponses);
    }

    @Override
    public List<VideoResponse> getFeaturedVideos() {
        Pageable pageable = PageRequest.of(0,5);
        List<Video> videos =videoRepository.findRandomPublishedVideo(pageable);

        return videos.stream().map(VideoResponse::fromEntity).toList();

    }
}
