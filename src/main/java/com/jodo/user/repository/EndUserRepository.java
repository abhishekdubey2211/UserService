package com.jodo.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jodo.user.model.entity.EndUser;

public interface EndUserRepository extends JpaRepository<EndUser, String> {
    Optional<EndUser> findByUserName(String userName);

    boolean existsByUserName(String userName);

    boolean existsByEmailId(String emailId);

    Optional<EndUser> findByEmailIdOrUserName(String emailId, String userName);
}
