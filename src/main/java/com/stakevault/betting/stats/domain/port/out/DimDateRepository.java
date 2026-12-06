package com.stakevault.betting.stats.domain.port.out;

import java.util.Optional;

import com.stakevault.betting.stats.domain.model.DimDate;

public interface DimDateRepository {

	void insertIfAbsent(DimDate dimDate);

	Optional<DimDate> findByKey(int dateKey);
}
