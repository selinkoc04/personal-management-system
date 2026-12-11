package com.pms.repository;

import com.pms.domain.AppUser;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    @Override
    @EntityGraph(attributePaths = {"employee"})
    List<AppUser> findAll(Sort sort);

    @EntityGraph(attributePaths = {"employee"})
    Optional<AppUser> findByUsernameIgnoreCase(String username);

    Optional<AppUser> findByEmployeeId(Long employeeId);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmployeeId(Long employeeId);
}
