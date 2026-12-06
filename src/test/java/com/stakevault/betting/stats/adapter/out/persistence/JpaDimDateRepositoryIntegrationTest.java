package com.stakevault.betting.stats.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import com.stakevault.betting.stats.config.TenantContextScope;
import com.stakevault.betting.stats.domain.model.DimDate;
import com.stakevault.betting.stats.domain.port.in.ProvisionTenantSchemaUseCase;
import com.stakevault.betting.stats.domain.port.out.DimDateRepository;
import com.stakevault.betting.stats.support.TenantSchemaIntegrationSupport;

class JpaDimDateRepositoryIntegrationTest extends TenantSchemaIntegrationSupport {

	private final DimDateRepository dimDateRepository;

	JpaDimDateRepositoryIntegrationTest(ProvisionTenantSchemaUseCase provisionTenantSchema, JdbcTemplate jdbcTemplate,
			DimDateRepository dimDateRepository) {
		super(provisionTenantSchema, jdbcTemplate);
		this.dimDateRepository = dimDateRepository;
	}

	@Test
	void shouldInsertOnceAndFindByKey() {
		DimDate date = DimDate.of(LocalDate.of(2026, 9, 6));

		try (var _ = TenantContextScope.open(schema)) {
			assertThat(dimDateRepository.findByKey(20260906)).isEmpty();

			dimDateRepository.insertIfAbsent(date);
			dimDateRepository.insertIfAbsent(date);

			DimDate found = dimDateRepository.findByKey(20260906).orElseThrow();
			assertThat(found).isEqualTo(date);
			assertThat(found.quarter()).isEqualTo(3);
			assertThat(found.dayOfWeek()).isEqualTo("SUNDAY");
			assertThat(found.weekend()).isTrue();
		}
	}
}
