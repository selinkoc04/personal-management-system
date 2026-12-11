package com.pms.repository;

import com.pms.domain.AssignmentHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentHistoryRepository extends JpaRepository<AssignmentHistory, Long> {

    @EntityGraph(attributePaths = {"department", "position"})
    List<AssignmentHistory> findByEmployeeIdOrderByStartDateDescIdDesc(Long employeeId);

    Optional<AssignmentHistory> findFirstByEmployeeIdAndEndDateIsNullOrderByStartDateDesc(Long employeeId);
}
