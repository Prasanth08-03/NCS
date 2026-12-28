package com.netflix.clone.com.netflix.clone.Util;

import com.netflix.clone.com.netflix.clone.Entity.User;
import com.netflix.clone.com.netflix.clone.Entity.Video;
import com.netflix.clone.com.netflix.clone.dao.UserRepository;
import com.netflix.clone.com.netflix.clone.dao.VideoRepository;
import com.netflix.clone.com.netflix.clone.exception.ResourceNotFound;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ServiceUtil {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VideoRepository videoRepository;

    public User getUserByEmailOrException(String email){
        return userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFound("User not found by email:"+email));

    }

    public  User getUserByIdOrException(Long id){
        return userRepository
                .findById(id)
                .orElseThrow(()-> new ResourceNotFound("User not found with id:" + id));
    }

    public Video getVideoByIdOrException(Long id){
        return videoRepository
                .findById(id)
                .orElseThrow(()-> new ResourceNotFound("video not found by id:" +id));
    }
}
