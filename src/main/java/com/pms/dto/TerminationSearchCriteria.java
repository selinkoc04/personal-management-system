package com.pms.dto;

import com.pms.domain.TerminationReason;

public record TerminationSearchCriteria(String keyword, TerminationReason reason, Integer year) {
}
