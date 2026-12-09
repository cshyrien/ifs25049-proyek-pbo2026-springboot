package org.delcom.ifs25049springbootdietworkouttracker.domain.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;

import java.util.Optional;

public interface IHealthProfileRepository extends IRepository<HealthProfile, Integer> {
    Optional<HealthProfile> findByUserId(int userId);
}
