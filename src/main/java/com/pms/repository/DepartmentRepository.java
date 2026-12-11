package com.pms.repository;

import com.pms.domain.Department;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA, bu arayüzün implementasyonunu çalışma zamanında üretir ve
 * bir bean olarak IoC container'a kaydeder. Servisler bu arayüzü constructor
 * injection ile alır; implementasyonun nasıl yazıldığını bilmezler.
 */
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    @Override
    @EntityGraph(attributePaths = {"parent", "manager"})
    List<Department> findAll(Sort sort);

    @EntityGraph(attributePaths = {"parent", "manager"})
    Optional<Department> findWithDetailsById(Long id);

    List<Department> findByActiveTrueOrderByNameAsc();

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    boolean existsByParentId(Long parentId);

    List<Department> findByManagerId(Long managerId);
}
