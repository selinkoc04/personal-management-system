package com.pms.repository;

import com.pms.domain.Employee;
import com.pms.domain.EmploymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    @Override
    @EntityGraph(attributePaths = {"department", "position"})
    Page<Employee> findAll(Specification<Employee> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"department", "position"})
    Optional<Employee> findWithDetailsByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"department", "position"})
    List<Employee> findByDeletedFalseAndStatusOrderByFirstNameAscLastNameAsc(EmploymentStatus status);

    @EntityGraph(attributePaths = {"department", "position"})
    List<Employee> findByDeletedFalseAndHireDateBetween(LocalDate from, LocalDate to);

    Optional<Employee> findTopByEmployeeNumberStartingWithOrderByEmployeeNumberDesc(String prefix);

    long countByDeletedFalseAndStatus(EmploymentStatus status);

    boolean existsByNationalId(String nationalId);

    boolean existsByNationalIdAndIdNot(String nationalId, Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByDepartmentIdAndDeletedFalse(Long departmentId);

    boolean existsByDepartmentIdAndDeletedFalseAndStatus(Long departmentId, EmploymentStatus status);

    boolean existsByPositionIdAndDeletedFalse(Long positionId);

    /** Departman bazında aktif personel sayıları: [departmentId, count] */
    @Query("""
            select e.department.id, count(e) from Employee e
            where e.deleted = false and e.status = :status
            group by e.department.id
            """)
    List<Object[]> countByDepartment(@Param("status") EmploymentStatus status);
}
