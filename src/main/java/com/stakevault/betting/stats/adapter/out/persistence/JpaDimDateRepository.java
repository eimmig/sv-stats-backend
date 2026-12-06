package com.stakevault.betting.stats.adapter.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.stakevault.betting.stats.domain.model.DimDate;
import com.stakevault.betting.stats.domain.port.out.DimDateRepository;

@Repository
public class JpaDimDateRepository implements DimDateRepository {

	private static final String KIND = "date";

	private final DimDateSpringDataRepository jpaRepository;
	private final KnownDimensions knownDimensions;

	public JpaDimDateRepository(DimDateSpringDataRepository jpaRepository, KnownDimensions knownDimensions) {
		this.jpaRepository = jpaRepository;
		this.knownDimensions = knownDimensions;
	}

	@Override
	public void insertIfAbsent(DimDate dimDate) {
		String key = Integer.toString(dimDate.dateKey());
		if (knownDimensions.contains(KIND, key)) {
			return;
		}
		jpaRepository.insertIfAbsent(dimDate.dateKey(), dimDate.fullDate(), dimDate.day(), dimDate.month(),
				dimDate.year(), dimDate.quarter(), dimDate.dayOfWeek(), dimDate.weekOfYear(), dimDate.weekend());
		knownDimensions.remember(KIND, key, dimDate);
	}

	@Override
	public Optional<DimDate> findByKey(int dateKey) {
		return jpaRepository.findById(dateKey).map(JpaDimDateRepository::toDomain);
	}

	private static DimDate toDomain(DimDateJpaEntity entity) {
		return new DimDate(entity.getDateKey(), entity.getFullDate(), entity.getDay(), entity.getMonth(),
				entity.getYear(), entity.getQuarter(), entity.getDayOfWeek(), entity.getWeekOfYear(),
				entity.isWeekend());
	}
}
