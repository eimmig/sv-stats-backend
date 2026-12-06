package com.stakevault.betting.stats.support;

import java.time.LocalDate;

import com.stakevault.betting.stats.domain.model.DimDate;
import com.stakevault.betting.stats.domain.port.out.DimDateRepository;

public final class DimDateFixtures {

	private DimDateFixtures() {
	}

	public static int ensure(DimDateRepository repository, int day, int month, int year) {
		DimDate date = DimDate.of(LocalDate.of(year, month, day));
		repository.insertIfAbsent(date);
		return date.dateKey();
	}
}
