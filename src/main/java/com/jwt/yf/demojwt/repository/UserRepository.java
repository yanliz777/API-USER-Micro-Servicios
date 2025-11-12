package com.jwt.yf.demojwt.repository;

import com.jwt.yf.demojwt.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsername(String username);

    @Query("""
       SELECT u
       FROM User u
       WHERE CAST(u.id AS string) LIKE %:q%
          OR u.username LIKE %:q%
          OR u.firstname LIKE %:q%
          OR u.lastname LIKE %:q%
          OR u.country LIKE %:q%
       """)
    Page<User> search(@Param("q") String q, Pageable pageable);

}
