package com.stakevault.betting.stats.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import com.stakevault.betting.stats.config.TenantContextScope;
import com.stakevault.betting.stats.domain.model.BetStatus;
import com.stakevault.betting.stats.domain.model.BetType;
import com.stakevault.betting.stats.domain.model.DimBettingHouse;
import com.stakevault.betting.stats.domain.model.DimLeague;
import com.stakevault.betting.stats.domain.model.DimMarket;
import com.stakevault.betting.stats.domain.model.DimSport;
import com.stakevault.betting.stats.domain.model.FactBet;
import com.stakevault.betting.stats.domain.model.TenantSchemaName;
import com.stakevault.betting.stats.domain.port.in.ProvisionTenantSchemaUseCase;
import com.stakevault.betting.stats.domain.port.out.DimBettingHouseRepository;
import com.stakevault.betting.stats.domain.port.out.DimDateRepository;
import com.stakevault.betting.stats.domain.port.out.DimLeagueRepository;
import com.stakevault.betting.stats.domain.port.out.DimMarketRepository;
import com.stakevault.betting.stats.domain.port.out.DimSportRepository;
import com.stakevault.betting.stats.domain.port.out.FactBetRepository;
import com.stakevault.betting.stats.support.DimDateFixtures;
import com.stakevault.betting.stats.support.TenantSchemaIntegrationSupport;

class JpaFactBetRepositoryIntegrationTest extends TenantSchemaIntegrationSupport {

	private final FactBetRepository factBetRepository;
	private final DimDateRepository dimDateRepository;
	private final DimBettingHouseRepository dimBettingHouseRepository;
	private final DimSportRepository dimSportRepository;
	private final DimLeagueRepository dimLeagueRepository;
	private final DimMarketRepository dimMarketRepository;

	JpaFactBetRepositoryIntegrationTest(ProvisionTenantSchemaUseCase provisionTenantSchema, JdbcTemplate jdbcTemplate,
			FactBetRepository factBetRepository, DimDateRepository dimDateRepository,
			DimBettingHouseRepository dimBettingHouseRepository, DimSportRepository dimSportRepository,
			DimLeagueRepository dimLeagueRepository, DimMarketRepository dimMarketRepository) {
		super(provisionTenantSchema, jdbcTemplate);
		this.factBetRepository = factBetRepository;
		this.dimDateRepository = dimDateRepository;
		this.dimBettingHouseRepository = dimBettingHouseRepository;
		this.dimSportRepository = dimSportRepository;
		this.dimLeagueRepository = dimLeagueRepository;
		this.dimMarketRepository = dimMarketRepository;
	}

	private FactBet newFactBet() {
		int dateId = DimDateFixtures.ensure(dimDateRepository, 6, 9, 2026);
		UUID bettingHouseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
		UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
		UUID leagueId = dimLeagueRepository.save(new DimLeague(UUID.randomUUID(), "League")).id();
		UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
		return new FactBet(UUID.randomUUID(), dateId, dateId, bettingHouseId, sportId, leagueId, marketId, null, null, null,
				BigDecimal.valueOf(100), null, null, null, BetStatus.PENDING, null, 1);
	}

	@Test
	void shouldSaveAndFindById() {
		try (var _ = TenantContextScope.open(schema)) {
			FactBet factBet = newFactBet();

			FactBet saved = factBetRepository.save(factBet);
			FactBet found = factBetRepository.findById(saved.id()).orElseThrow();

			assertThat(found.id()).isEqualTo(saved.id());
			assertThat(found.placedDateKey()).isEqualTo(saved.placedDateKey());
			assertThat(found.settledDateKey()).isEqualTo(saved.settledDateKey());
			assertThat(found.bettingHouseId()).isEqualTo(saved.bettingHouseId());
			assertThat(found.stake()).isEqualByComparingTo(saved.stake());
			assertThat(found.status()).isEqualTo(BetStatus.PENDING);
			assertThat(found.profit()).isNull();
			assertThat(found.isWin()).isNull();
			assertThat(found.betCount()).isEqualTo(1);
		}
	}

	@Test
	void shouldUpdateExistingRowInsteadOfInsertingADuplicate() {
		try (var _ = TenantContextScope.open(schema)) {
			FactBet inserted = factBetRepository.save(newFactBet());
			FactBet settled = new FactBet(inserted.id(), inserted.placedDateKey(), inserted.settledDateKey(), inserted.bettingHouseId(),
					inserted.sportId(), inserted.leagueId(), inserted.marketId(), inserted.tipsterId(),
					inserted.team1Id(), inserted.team2Id(), inserted.stake(), inserted.odd(),
					BigDecimal.valueOf(150), true, BetStatus.WON, inserted.betType(), 1);

			factBetRepository.save(settled);

			Integer rowCount = jdbcTemplate.queryForObject(
					"SELECT count(*) FROM \"" + schema.value() + "\".fact_bet WHERE id = ?", Integer.class,
					inserted.id());
			assertThat(rowCount).isEqualTo(1);
			FactBet found = factBetRepository.findById(inserted.id()).orElseThrow();
			assertThat(found.status()).isEqualTo(BetStatus.WON);
			assertThat(found.profit()).isEqualByComparingTo(BigDecimal.valueOf(150));
			assertThat(found.isWin()).isTrue();
		}
	}

	@Test
	void shouldInsertOnlyOnceAndKeepTheExistingRowWhenTheIdAlreadyExists() {
		try (var _ = TenantContextScope.open(schema)) {
			FactBet first = newFactBet();
			FactBet competing = new FactBet(first.id(), first.placedDateKey(), first.settledDateKey(), first.bettingHouseId(), first.sportId(),
					first.leagueId(), first.marketId(), null, null, null, first.stake(), BigDecimal.valueOf(2),
					BigDecimal.valueOf(150), true, BetStatus.WON, BetType.LIVE, 1);

			boolean firstInserted = factBetRepository.insertIfAbsent(first);
			boolean competingInserted = factBetRepository.insertIfAbsent(competing);

			assertThat(firstInserted).isTrue();
			assertThat(competingInserted).isFalse();
			FactBet found = factBetRepository.findById(first.id()).orElseThrow();
			assertThat(found.status()).isEqualTo(BetStatus.PENDING);
			assertThat(found.betType()).isNull();
			assertThat(found.profit()).isNull();
		}
	}

	@Test
	void shouldPersistEveryColumnWhenInsertingIfAbsent() {
		try (var _ = TenantContextScope.open(schema)) {
			FactBet base = newFactBet();
			FactBet settled = new FactBet(base.id(), base.placedDateKey(), base.settledDateKey(), base.bettingHouseId(), base.sportId(),
					base.leagueId(), base.marketId(), null, null, null, base.stake(), BigDecimal.valueOf(2),
					BigDecimal.valueOf(100), true, BetStatus.WON, BetType.LIVE, 1);

			factBetRepository.insertIfAbsent(settled);

			FactBet found = factBetRepository.findById(settled.id()).orElseThrow();
			assertThat(found.status()).isEqualTo(BetStatus.WON);
			assertThat(found.betType()).isEqualTo(BetType.LIVE);
			assertThat(found.odd()).isEqualByComparingTo(BigDecimal.valueOf(2));
			assertThat(found.profit()).isEqualByComparingTo(BigDecimal.valueOf(100));
			assertThat(found.isWin()).isTrue();
			assertThat(found.tipsterId()).isNull();
		}
	}

	@Test
	void shouldIsolateRowsBetweenTenantSchemas() {
		String otherSlug = "test-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
		TenantSchemaName otherSchema = TenantSchemaName.fromSlug(otherSlug);
		provisionTenantSchema.ensureSchemaExists(otherSlug);

		try {
			FactBet inFirstTenant;
			FactBet inOtherTenant;
			try (var _ = TenantContextScope.open(schema)) {
				inFirstTenant = factBetRepository.save(newFactBet());
			}
			try (var _ = TenantContextScope.open(otherSchema)) {
				inOtherTenant = factBetRepository.save(newFactBet());
			}

			try (var _ = TenantContextScope.open(schema)) {
				assertThat(factBetRepository.findById(inFirstTenant.id())).isPresent();
				assertThat(factBetRepository.findById(inOtherTenant.id())).isEmpty();
			}
			try (var _ = TenantContextScope.open(otherSchema)) {
				assertThat(factBetRepository.findById(inOtherTenant.id())).isPresent();
				assertThat(factBetRepository.findById(inFirstTenant.id())).isEmpty();
			}
		} finally {
			jdbcTemplate.execute("DROP SCHEMA IF EXISTS \"" + otherSchema.value() + "\" CASCADE");
		}
	}
}
