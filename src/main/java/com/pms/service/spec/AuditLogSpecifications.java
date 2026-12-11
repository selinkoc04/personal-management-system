package com.pms.service.spec;

import com.pms.domain.AuditLog;
import com.pms.dto.AuditLogSearchCriteria;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class AuditLogSpecifications {

    private AuditLogSpecifications() {
    }

    public static Specification<AuditLog> matching(AuditLogSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (criteria != null && SpecUtils.hasText(criteria.entityType())) {
                predicates.add(cb.equal(root.get("entityType"), criteria.entityType()));
            }
            if (criteria != null && SpecUtils.hasText(criteria.username())) {
                predicates.add(cb.like(cb.lower(root.get("username")), SpecUtils.likePattern(criteria.username())));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
