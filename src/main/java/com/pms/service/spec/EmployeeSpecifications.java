package com.pms.service.spec;

import com.pms.domain.Employee;
import com.pms.dto.EmployeeSearchCriteria;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/** Personel listesindeki arama/filtreleme koşullarını dinamik olarak oluşturur (JPA Criteria API). */
public final class EmployeeSpecifications {

    private EmployeeSpecifications() {
    }

    public static Specification<Employee> matching(EmployeeSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            if (criteria == null) {
                return cb.and(predicates.toArray(Predicate[]::new));
            }
            if (SpecUtils.hasText(criteria.keyword())) {
                String pattern = SpecUtils.likePattern(criteria.keyword());
                predicates.add(cb.or(
                        cb.like(cb.lower(cb.concat(cb.concat(root.get("firstName"), " "), root.get("lastName"))), pattern),
                        cb.like(cb.lower(root.get("employeeNumber")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern),
                        cb.like(root.get("nationalId"), pattern)));
            }
            if (criteria.departmentId() != null) {
                predicates.add(cb.equal(root.get("department").get("id"), criteria.departmentId()));
            }
            if (criteria.positionId() != null) {
                predicates.add(cb.equal(root.get("position").get("id"), criteria.positionId()));
            }
            if (criteria.status() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.status()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
