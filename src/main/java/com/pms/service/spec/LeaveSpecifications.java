package com.pms.service.spec;

import com.pms.domain.Employee;
import com.pms.domain.LeaveRecord;
import com.pms.dto.LeaveSearchCriteria;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class LeaveSpecifications {

    private LeaveSpecifications() {
    }

    public static Specification<LeaveRecord> matching(LeaveSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            Join<LeaveRecord, Employee> employee = root.join("employee");
            predicates.add(cb.isFalse(employee.get("deleted")));
            if (criteria == null) {
                return cb.and(predicates.toArray(Predicate[]::new));
            }
            if (SpecUtils.hasText(criteria.keyword())) {
                String pattern = SpecUtils.likePattern(criteria.keyword());
                predicates.add(cb.or(
                        cb.like(cb.lower(cb.concat(cb.concat(employee.get("firstName"), " "), employee.get("lastName"))), pattern),
                        cb.like(cb.lower(employee.get("employeeNumber")), pattern)));
            }
            if (criteria.departmentId() != null) {
                predicates.add(cb.equal(employee.get("department").get("id"), criteria.departmentId()));
            }
            if (criteria.leaveType() != null) {
                predicates.add(cb.equal(root.get("leaveType"), criteria.leaveType()));
            }
            if (criteria.status() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.status()));
            }
            if (criteria.year() != null) {
                predicates.add(cb.between(root.get("startDate"),
                        LocalDate.of(criteria.year(), 1, 1), LocalDate.of(criteria.year(), 12, 31)));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
