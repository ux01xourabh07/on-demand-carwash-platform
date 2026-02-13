package com.carwash.authenticate_service.repository;

import com.carwash.authenticate_service.model.User;
import com.carwash.authenticate_service.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface AuthUserDAO extends JpaRepository<User,Long>
{

    @Query("SELECT u FROM User u WHERE (u.username = :input OR u.email = :input) AND u.active = true")
    Optional<User> findByUsernameOrEmailAndActiveIsTrue(@Param("input") String input);

    boolean existsByUsernameOrEmail(String username, String email);


    List<User> findByRole(Role role);


    Optional<User> findByUsernameOrEmail(String username, String username1);
}
