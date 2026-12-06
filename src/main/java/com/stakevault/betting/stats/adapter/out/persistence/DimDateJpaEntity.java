package com.stakevault.betting.stats.adapter.out.persistence;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "dim_date")
@Getter
@NoArgsConstructor
public class DimDateJpaEntity {

	@Id
	@Column(name = "date_key")
	private int dateKey;

	@Column(name = "full_date", nullable = false)
	private LocalDate fullDate;

	@Column(nullable = false)
	private int day;

	@Column(nullable = false)
	private int month;

	@Column(nullable = false)
	private int year;

	@Column(nullable = false)
	private int quarter;

	@Column(name = "day_of_week", nullable = false)
	private String dayOfWeek;

	@Column(name = "week_of_year", nullable = false)
	private int weekOfYear;

	@Column(name = "is_weekend", nullable = false)
	private boolean weekend;
}
