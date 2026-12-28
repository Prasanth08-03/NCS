package com.netflix.clone.com.netflix.clone.dao;

import com.netflix.clone.com.netflix.clone.Entity.User;
import com.netflix.clone.com.netflix.clone.Entity.Video;
import com.netflix.clone.com.netflix.clone.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

   Optional <User> findByEmail(String email);


    boolean existsByEmail(String email);


    Optional <User> findByVerificationToken(String token);

    Optional <User >findByPasswordResetToken(String passwordResetPassword);

    long countByRoleAndActive(Role role, boolean active);

    @Query("""
    SELECT v 
    FROM Video v 
    WHERE v.published = true 
    AND (
        LOWER(v.title) LIKE LOWER(CONCAT('%', :search, '%')) 
        OR LOWER(v.description) LIKE LOWER(CONCAT('%', :search, '%'))
    )
    ORDER BY v.createdAt DESC
""")

    Page<User> searchUser(@Param("search") String search, Pageable pageable);

    long countByRole(Role role);
    @Query("""
    SELECT v.id 
    FROM User u 
    JOIN u.watchList v 
    WHERE u.email = :email 
    AND v.id IN :videosId
""")
    Set<Long> findWatchListId(@Param("email") String email, @Param("videosId") List<Long> videosId);


    @Query("""
        SELECT v FROM User u
        JOIN u.watchList v
        WHERE u.id = :userId
          AND v.published = true
          AND (
                LOWER(v.title) LIKE LOWER(CONCAT('%', :search, '%'))
             OR LOWER(v.description) LIKE LOWER(CONCAT('%', :search, '%'))
          )
    """)
    Page<Video> searchWatchListByUserId(@Param("userId") Long userId, @Param("search") String search, Pageable pageable);


    @Query("""
        SELECT v FROM User u
        JOIN u.watchList v
        WHERE u.id = :userId
          AND v.published = true
    """)
    Page<Video> findWatchListByUserId(@Param("userId") Long id, Pageable pageable);
}
