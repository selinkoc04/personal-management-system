package com.pms.service;

import com.pms.domain.Termination;
import com.pms.dto.TerminationForm;
import com.pms.dto.TerminationSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface TerminationService {

    Termination terminate(Long employeeId, TerminationForm form);

    Page<Termination> search(TerminationSearchCriteria criteria, Pageable pageable);

    Optional<Termination> findByEmployee(Long employeeId);
}
