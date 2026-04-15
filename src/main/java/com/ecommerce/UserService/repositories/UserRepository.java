package com.ecommerce.UserService.repositories;

import com.ecommerce.UserService.entities.Role;
import com.ecommerce.UserService.entities.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role=:role " +
            "AND u.isActive=true and u.deletedAt IS NULL")
    long countActiveAdmins(@Param("role") Role role);

    @Query("SELECT u FROM User u WHERE " +
            "(:isActive IS NULL OR u.isActive = :isActive) AND " +
            "(:role IS NULL OR u.role = :role)")
    Page<User> findAllWithFilters(@Param("isActive") Boolean isActive,
                                  @Param("role") Role role,
                                  Pageable pageable);

}
