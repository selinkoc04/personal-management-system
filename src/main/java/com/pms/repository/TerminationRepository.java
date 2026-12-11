package com.pms.repository;

import com.pms.domain.Termination;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TerminationRepository extends JpaRepository<Termination, Long>, JpaSpecificationExecutor<Termination> {

    @Override
    @EntityGraph(attributePaths = {"employee", "employee.department", "employee.position"})
    Page<Termination> findAll(Specification<Termination> spec, Pageable pageable);

    Optional<Termination> findByEmployeeId(Long employeeId);

    boolean existsByEmployeeId(Long employeeId);

    List<Termination> findByTerminationDateBetween(LocalDate from, LocalDate to);
}
