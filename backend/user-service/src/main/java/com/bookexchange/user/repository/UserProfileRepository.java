package com.bookexchange.user.repository;

import com.bookexchange.user.domain.UserProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserProfileRepository extends JpaRepository<UserProfile, String> {

    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);

    Page<UserProfile> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
            String u, String e, String f, Pageable pageable);


    Page<UserProfile> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String username, String email, Pageable pageable);

    @Query("""
        select u from UserProfile u
        where lower(u.username) like lower(concat('%', :q, '%'))
           or lower(u.email)    like lower(concat('%', :q, '%'))
    """)
    Page<UserProfile> searchByUsernameOrEmail(@Param("q") String q, Pageable pageable);

}
