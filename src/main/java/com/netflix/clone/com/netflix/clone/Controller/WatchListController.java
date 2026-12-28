package com.netflix.clone.com.netflix.clone.Controller;

import com.netflix.clone.com.netflix.clone.Service.WatchlistService;
import com.netflix.clone.com.netflix.clone.dto.response.MessageResponse;
import com.netflix.clone.com.netflix.clone.dto.response.PageResponse;
import com.netflix.clone.com.netflix.clone.dto.response.VideoResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/watchlist")
public class WatchListController {

    @Autowired
    private WatchlistService watchlistService;

    @PostMapping("/{videoId}")
    public ResponseEntity<MessageResponse> addToWatchList(@PathVariable Long videoId, Authentication authentication){
        String email = authentication.getName();
        return ResponseEntity.ok(watchlistService.addToWatchList(email,videoId));
    }

    @DeleteMapping("/{videoId}")

    public ResponseEntity<MessageResponse> removeFromWatchList(@PathVariable Long videoId,Authentication authentication){
        String email = authentication.getName();
        return ResponseEntity.ok(watchlistService.removeFromWatchList(email,videoId));
    }
    @GetMapping
    public ResponseEntity<PageResponse<VideoResponse>> getWatchList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10")int size,
            @RequestParam(required = false)String search,Authentication authentication){

        String email = authentication.getName();

   PageResponse<VideoResponse> response =watchlistService.getWatchListPaginated(email,page,size,search);
   return ResponseEntity.ok(response);
    }
}
