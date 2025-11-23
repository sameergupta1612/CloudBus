package com.nrifintech.training.backend.repository;

import com.nrifintech.training.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @Query("select user from User user where user.credentials.email = :email")
    Optional<User> findUserByEmail(String email);
    
    @Query("select u from User u join u.bookings b WHERE b.pnr = :pnr")
    Optional<User> findUserByPnr(String pnr);

    @Query("select case when count(u) > 0 then true else false end from User u where u.credentials.email = :email")
    Boolean existsByEmail(String email);
}
