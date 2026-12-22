package com.eic.auth_service.repository;

import com.eic.auth_service.entity.MyUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<MyUser,Long>
{
    Optional <MyUser> findByEmail(String email);
    boolean existsByEmail(String email);
}
