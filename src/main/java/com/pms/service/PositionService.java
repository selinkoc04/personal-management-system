package com.pms.service;

import com.pms.domain.Position;
import com.pms.dto.PositionForm;

import java.util.List;

public interface PositionService {

    List<Position> findAll();

    List<Position> findActive();

    Position getById(Long id);

    PositionForm toForm(Long id);

    Position save(PositionForm form);

    void toggleActive(Long id);

    void delete(Long id);
}
