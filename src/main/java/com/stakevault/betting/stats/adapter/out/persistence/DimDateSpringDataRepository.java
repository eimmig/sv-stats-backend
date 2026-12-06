package com.stakevault.betting.stats.adapter.out.persistence;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

interface DimDateSpringDataRepository extends JpaRepository<DimDateJpaEntity, Integer> {

	@Transactional
	@Modifying(flushAutomatically = true)
	@Query(value = """
			INSERT INTO dim_date (date_key, full_date, day, month, year, quarter, day_of_week, week_of_year, is_weekend)
			VALUES (:dateKey, :fullDate, :day, :month, :year, :quarter, :dayOfWeek, :weekOfYear, :weekend)
			ON CONFLICT DO NOTHING
			""", nativeQuery = true)
	void insertIfAbsent(@Param("dateKey") int dateKey, @Param("fullDate") LocalDate fullDate, @Param("day") int day,
			@Param("month") int month, @Param("year") int year, @Param("quarter") int quarter,
			@Param("dayOfWeek") String dayOfWeek, @Param("weekOfYear") int weekOfYear,
			@Param("weekend") boolean weekend);
}
