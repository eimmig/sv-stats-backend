package com.stakevault.betting.stats.domain.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.IsoFields;

public record DimDate(int dateKey, LocalDate fullDate, int day, int month, int year, int quarter, String dayOfWeek,
		int weekOfYear, boolean weekend) {

	public static DimDate of(LocalDate date) {
		DayOfWeek dayOfWeek = date.getDayOfWeek();
		return new DimDate(keyOf(date), date, date.getDayOfMonth(), date.getMonthValue(), date.getYear(),
				date.get(IsoFields.QUARTER_OF_YEAR), dayOfWeek.name(), date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR),
				dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY);
	}

	public static int keyOf(LocalDate date) {
		return date.getYear() * 10_000 + date.getMonthValue() * 100 + date.getDayOfMonth();
	}
}
