package com.pms.repository;

import com.pms.domain.Position;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PositionRepository extends JpaRepository<Position, Long> {

    @Override
    @EntityGraph(attributePaths = {"department"})
    List<Position> findAll(Sort sort);

    @EntityGraph(attributePaths = {"department"})
    List<Position> findByActiveTrueOrderByTitleAsc();

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    boolean existsByDepartmentId(Long departmentId);
}
