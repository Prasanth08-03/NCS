package com.netflix.clone.com.netflix.clone.ServiceImpl;

import com.netflix.clone.com.netflix.clone.Entity.User;
import com.netflix.clone.com.netflix.clone.Entity.Video;
import com.netflix.clone.com.netflix.clone.Service.WatchlistService;
import com.netflix.clone.com.netflix.clone.Util.PaginationUtil;
import com.netflix.clone.com.netflix.clone.Util.ServiceUtil;
import com.netflix.clone.com.netflix.clone.dao.UserRepository;
import com.netflix.clone.com.netflix.clone.dao.VideoRepository;
import com.netflix.clone.com.netflix.clone.dto.response.MessageResponse;
import com.netflix.clone.com.netflix.clone.dto.response.PageResponse;
import com.netflix.clone.com.netflix.clone.dto.response.VideoResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class WatchListServiceImpl implements WatchlistService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private ServiceUtil serviceUtil;

    @Override
    public MessageResponse addToWatchList(String email, Long videoId) {
        User user=serviceUtil.getUserByEmailOrException(email);

        Video video =serviceUtil.getVideoByIdOrException(videoId);

        user.addToWatchList(video);
        userRepository.save(user);
        return new MessageResponse("video added to watchlist successfully");
    }

    @Override
    public MessageResponse removeFromWatchList(String email, Long videoId) {
        User user = serviceUtil.getUserByEmailOrException(email);

        Video video =serviceUtil.getVideoByIdOrException(videoId);

        user.removeFromWatchList(video);
        userRepository.save(user);
        return new MessageResponse("video removed from watchlist successfully");
    }

    @Override
    public PageResponse<VideoResponse> getWatchListPaginated(String email, int page, int size, String search) {
        User user =serviceUtil.getUserByEmailOrException(email);

        Pageable pageable = PaginationUtil.createPageRequest(page,size);
        Page<Video> videoPage;


        if(search!=null && !search.trim().isEmpty()){
            videoPage =userRepository.searchWatchListByUserId(user.getId(),search.trim(),pageable);
        }else{
            videoPage =userRepository.findWatchListByUserId(user.getId(),pageable);

        }
        return PaginationUtil.toPageResponse(videoPage,VideoResponse::fromEntity);
    }
}
