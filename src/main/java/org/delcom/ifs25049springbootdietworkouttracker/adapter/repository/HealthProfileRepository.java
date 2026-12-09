package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IHealthProfileRepository;

import java.util.Optional;

public class HealthProfileRepository extends AutoIdInMemoryRepository<HealthProfile>
        implements IHealthProfileRepository {

    public HealthProfileRepository() {
        super(HealthProfile::getId, HealthProfile::withId);
    }

    @Override
    public Optional<HealthProfile> findByUserId(int userId) {
        return data.stream().filter(profile -> profile.getUserId() == userId).findFirst();
    }
}
