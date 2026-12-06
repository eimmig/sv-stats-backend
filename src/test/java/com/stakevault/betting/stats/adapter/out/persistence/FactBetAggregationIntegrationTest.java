package com.stakevault.betting.stats.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import com.stakevault.betting.stats.config.TenantContextScope;
import com.stakevault.betting.stats.domain.model.BetAggregate;
import com.stakevault.betting.stats.domain.model.BetStatus;
import com.stakevault.betting.stats.domain.model.BetType;
import com.stakevault.betting.stats.domain.model.DailyBetAggregate;
import com.stakevault.betting.stats.domain.model.DimBettingHouse;
import com.stakevault.betting.stats.domain.model.DimLeague;
import com.stakevault.betting.stats.domain.model.DimMarket;
import com.stakevault.betting.stats.domain.model.DimSport;
import com.stakevault.betting.stats.domain.model.DimTeam;
import com.stakevault.betting.stats.domain.model.DimTipster;
import com.stakevault.betting.stats.domain.model.FactBet;
import com.stakevault.betting.stats.domain.model.SegmentedBetAggregate;
import com.stakevault.betting.stats.domain.model.StatisticsFilter;
import com.stakevault.betting.stats.domain.port.in.ProvisionTenantSchemaUseCase;
import com.stakevault.betting.stats.domain.port.out.DimBettingHouseRepository;
import com.stakevault.betting.stats.domain.port.out.DimDateRepository;
import com.stakevault.betting.stats.domain.port.out.DimLeagueRepository;
import com.stakevault.betting.stats.domain.port.out.DimMarketRepository;
import com.stakevault.betting.stats.domain.port.out.DimSportRepository;
import com.stakevault.betting.stats.domain.port.out.DimTeamRepository;
import com.stakevault.betting.stats.domain.port.out.DimTipsterRepository;
import com.stakevault.betting.stats.domain.port.out.FactBetRepository;
import com.stakevault.betting.stats.support.TenantSchemaIntegrationSupport;
import com.stakevault.betting.stats.support.DimDateFixtures;

class FactBetAggregationIntegrationTest extends TenantSchemaIntegrationSupport {

	private final FactBetRepository factBetRepository;
	private final DimDateRepository dimDateRepository;
	private final DimBettingHouseRepository dimBettingHouseRepository;
	private final DimSportRepository dimSportRepository;
	private final DimLeagueRepository dimLeagueRepository;
	private final DimMarketRepository dimMarketRepository;
	private final DimTipsterRepository dimTipsterRepository;
	private final DimTeamRepository dimTeamRepository;

	FactBetAggregationIntegrationTest(ProvisionTenantSchemaUseCase provisionTenantSchema, JdbcTemplate jdbcTemplate,
			FactBetRepository factBetRepository, DimDateRepository dimDateRepository,
			DimBettingHouseRepository dimBettingHouseRepository, DimSportRepository dimSportRepository,
			DimLeagueRepository dimLeagueRepository, DimMarketRepository dimMarketRepository,
			DimTipsterRepository dimTipsterRepository, DimTeamRepository dimTeamRepository) {
		super(provisionTenantSchema, jdbcTemplate);
		this.factBetRepository = factBetRepository;
		this.dimDateRepository = dimDateRepository;
		this.dimBettingHouseRepository = dimBettingHouseRepository;
		this.dimSportRepository = dimSportRepository;
		this.dimLeagueRepository = dimLeagueRepository;
		this.dimMarketRepository = dimMarketRepository;
		this.dimTipsterRepository = dimTipsterRepository;
		this.dimTeamRepository = dimTeamRepository;
	}

	private int newDateId() {
		return newDateId(6, 9, 2026);
	}

	private int newDateId(int day, int month, int year) {
		return DimDateFixtures.ensure(dimDateRepository, day, month, year);
	}

	private UUID newLeagueId() {
		return dimLeagueRepository.save(new DimLeague(UUID.randomUUID(), "League")).id();
	}

	private FactBet settledBet(UUID bettingHouseId, UUID sportId, UUID marketId, BigDecimal stake, BigDecimal profit,
			boolean isWin) {
		return settledBet(newDateId(), bettingHouseId, sportId, marketId, stake, profit, isWin);
	}

	private FactBet settledBet(int dateId, UUID bettingHouseId, UUID sportId, UUID marketId, BigDecimal stake,
			BigDecimal profit, boolean isWin) {
		return new FactBet(UUID.randomUUID(), dateId, dateId, bettingHouseId, sportId, newLeagueId(), marketId, null, null,
				null, stake, null, profit, isWin, isWin ? BetStatus.WON : BetStatus.LOST, null, 1);
	}

	private FactBet pendingBet(UUID bettingHouseId, UUID sportId, UUID marketId, BigDecimal stake) {
		return new FactBet(UUID.randomUUID(), newDateId(), newDateId(), bettingHouseId, sportId, newLeagueId(), marketId, null,
				null, null, stake, null, null, null, BetStatus.PENDING, null, 1);
	}

	private FactBet voidBet(UUID bettingHouseId, UUID sportId, UUID marketId, BigDecimal stake) {
		return new FactBet(UUID.randomUUID(), newDateId(), newDateId(), bettingHouseId, sportId, newLeagueId(), marketId, null,
				null, null, stake, null, BigDecimal.ZERO, false, BetStatus.VOID, null, 1);
	}

	private FactBet settledBetWithTypeAndOdd(UUID bettingHouseId, UUID sportId, UUID marketId, BigDecimal stake,
			BigDecimal odd, BigDecimal profit, BetStatus status, BetType betType) {
		return new FactBet(UUID.randomUUID(), newDateId(), newDateId(), bettingHouseId, sportId, newLeagueId(), marketId, null,
				null, null, stake, odd, profit, status == BetStatus.WON, status, betType, 1);
	}

	private FactBet settledBetForLeagueAndTipster(UUID leagueId, UUID tipsterId, UUID bettingHouseId, UUID sportId,
			UUID marketId, BigDecimal stake, BigDecimal profit, boolean isWin) {
		return new FactBet(UUID.randomUUID(), newDateId(), newDateId(), bettingHouseId, sportId, leagueId, marketId, tipsterId,
				null, null, stake, null, profit, isWin, isWin ? BetStatus.WON : BetStatus.LOST, null, 1);
	}

	private FactBet settledBetForTeams(UUID team1Id, UUID team2Id, UUID bettingHouseId, UUID sportId, UUID marketId,
			BigDecimal stake, BigDecimal profit, boolean isWin) {
		return new FactBet(UUID.randomUUID(), newDateId(), newDateId(), bettingHouseId, sportId, newLeagueId(), marketId, null,
				team1Id, team2Id, stake, null, profit, isWin, isWin ? BetStatus.WON : BetStatus.LOST, null, 1);
	}

	@Test
	void shouldExcludePendingBetsFromOverallAggregate() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			factBetRepository.save(settledBet(houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(50), true));
			factBetRepository.save(settledBet(houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(-100), false));
			factBetRepository.save(voidBet(houseId, sportId, marketId, BigDecimal.valueOf(100)));
			factBetRepository.save(pendingBet(houseId, sportId, marketId, BigDecimal.valueOf(999)));

			BetAggregate aggregate = factBetRepository.aggregateOverall(StatisticsFilter.none());

			assertThat(aggregate.totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(300));
			assertThat(aggregate.netProfit()).isEqualByComparingTo(BigDecimal.valueOf(-50));
			assertThat(aggregate.wonCount()).isEqualTo(1);
			assertThat(aggregate.settledCount()).isEqualTo(3);
		}
	}

	@Test
	void shouldReturnZeroedAggregateWhenNoSettledBetExists() {
		try (var _ = TenantContextScope.open(schema)) {
			BetAggregate aggregate = factBetRepository.aggregateOverall(StatisticsFilter.none());

			assertThat(aggregate.totalStaked()).isEqualByComparingTo(BigDecimal.ZERO);
			assertThat(aggregate.netProfit()).isEqualByComparingTo(BigDecimal.ZERO);
			assertThat(aggregate.wonCount()).isZero();
			assertThat(aggregate.settledCount()).isZero();
		}
	}

	@Test
	void shouldAggregateBySportConsideringOnlyItsOwnBets() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			UUID soccerId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Soccer")).id();
			UUID tennisId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Tennis")).id();
			factBetRepository.save(
					settledBet(houseId, soccerId, marketId, BigDecimal.valueOf(100), BigDecimal.valueOf(50), true));
			factBetRepository.save(
					settledBet(houseId, soccerId, marketId, BigDecimal.valueOf(100), BigDecimal.valueOf(50), true));
			factBetRepository.save(
					settledBet(houseId, tennisId, marketId, BigDecimal.valueOf(100), BigDecimal.valueOf(-100), false));
			factBetRepository.save(pendingBet(houseId, tennisId, marketId, BigDecimal.valueOf(999)));

			var bySport = factBetRepository.aggregateBySport(StatisticsFilter.none());

			SegmentedBetAggregate soccer = bySport.stream()
					.filter(segment -> segment.dimensionId().equals(soccerId.toString()))
					.findFirst()
					.orElseThrow();
			assertThat(soccer.dimensionName()).isEqualTo("Soccer");
			assertThat(soccer.aggregate().totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(200));
			assertThat(soccer.aggregate().netProfit()).isEqualByComparingTo(BigDecimal.valueOf(100));
			assertThat(soccer.aggregate().wonCount()).isEqualTo(2);
			assertThat(soccer.aggregate().settledCount()).isEqualTo(2);

			SegmentedBetAggregate tennis = bySport.stream()
					.filter(segment -> segment.dimensionId().equals(tennisId.toString()))
					.findFirst()
					.orElseThrow();
			assertThat(tennis.dimensionName()).isEqualTo("Tennis");
			assertThat(tennis.aggregate().totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(100));
			assertThat(tennis.aggregate().settledCount()).isEqualTo(1);
		}
	}

	@Test
	void shouldAggregateByMarket() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Over/Under")).id();
			factBetRepository.save(
					settledBet(houseId, sportId, marketId, BigDecimal.valueOf(100), BigDecimal.valueOf(50), true));

			var byMarket = factBetRepository.aggregateByMarket(StatisticsFilter.none());

			SegmentedBetAggregate segment = byMarket.stream()
					.filter(s -> s.dimensionId().equals(marketId.toString()))
					.findFirst()
					.orElseThrow();
			assertThat(segment.dimensionName()).isEqualTo("Over/Under");
			assertThat(segment.aggregate().totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(100));
			assertThat(segment.aggregate().wonCount()).isEqualTo(1);
		}
	}

	@Test
	void shouldAggregateByBettingHouse() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "Bet365")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			factBetRepository.save(
					settledBet(houseId, sportId, marketId, BigDecimal.valueOf(100), BigDecimal.valueOf(-100), false));

			var byHouse = factBetRepository.aggregateByBettingHouse(StatisticsFilter.none());

			SegmentedBetAggregate segment = byHouse.stream()
					.filter(s -> s.dimensionId().equals(houseId.toString()))
					.findFirst()
					.orElseThrow();
			assertThat(segment.dimensionName()).isEqualTo("Bet365");
			assertThat(segment.aggregate().netProfit()).isEqualByComparingTo(BigDecimal.valueOf(-100));
			assertThat(segment.aggregate().wonCount()).isZero();
			assertThat(segment.aggregate().settledCount()).isEqualTo(1);
		}
	}

	@Test
	void shouldExcludeOtherSportsWhenFilteredBySportId() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			UUID soccerId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Soccer")).id();
			UUID tennisId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Tennis")).id();
			factBetRepository.save(
					settledBet(houseId, soccerId, marketId, BigDecimal.valueOf(100), BigDecimal.valueOf(50), true));
			factBetRepository.save(
					settledBet(houseId, tennisId, marketId, BigDecimal.valueOf(100), BigDecimal.valueOf(-100), false));

			BetAggregate aggregate = factBetRepository
					.aggregateOverall(new StatisticsFilter(null, soccerId, null, null, null, null, null));

			assertThat(aggregate.totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(100));
			assertThat(aggregate.settledCount()).isEqualTo(1);
			assertThat(aggregate.wonCount()).isEqualTo(1);
		}
	}

	@Test
	void shouldComputeLostVoidPreLiveAndAvgOddOnOverallAggregate() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(2.0), BigDecimal.valueOf(100), BetStatus.WON, BetType.PRE));
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(1.5), BigDecimal.valueOf(-100), BetStatus.LOST, BetType.LIVE));
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(100), null,
					BigDecimal.ZERO, BetStatus.VOID, null));

			BetAggregate aggregate = factBetRepository.aggregateOverall(StatisticsFilter.none());

			assertThat(aggregate.wonCount()).isEqualTo(1);
			assertThat(aggregate.lostCount()).isEqualTo(1);
			assertThat(aggregate.voidCount()).isEqualTo(1);
			assertThat(aggregate.preCount()).isEqualTo(1);
			assertThat(aggregate.liveCount()).isEqualTo(1);
			assertThat(aggregate.settledCount()).isEqualTo(3);
			assertThat(aggregate.avgOdd()).isEqualByComparingTo(BigDecimal.valueOf(1.75));
		}
	}

	@Test
	void shouldReturnNullAvgOddWhenNoSettledBetHasOdd() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			factBetRepository.save(settledBet(houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(50), true));

			BetAggregate aggregate = factBetRepository.aggregateOverall(StatisticsFilter.none());

			assertThat(aggregate.avgOdd()).isNull();
			assertThat(aggregate.preCount()).isZero();
			assertThat(aggregate.liveCount()).isZero();
		}
	}

	@Test
	void shouldComputeImpliedProbabilityFromDecidedBetsWithOddAndRoiSumsFromAllSettledBets() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			// decididas com odd: entram na probabilidade implicita (1/2,0 e 1/1,6)
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(2.0), BigDecimal.valueOf(100), BetStatus.WON, BetType.PRE));
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(50),
					BigDecimal.valueOf(1.6), BigDecimal.valueOf(-50), BetStatus.LOST, BetType.PRE));
			// decidida sem odd (linha anterior a coluna odd): fora da implicita, dentro dos somatorios
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(30), null,
					BigDecimal.valueOf(15), BetStatus.WON, BetType.PRE));
			// devolvida: fora da implicita, dentro dos somatorios do ROI
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(20),
					BigDecimal.valueOf(3.0), BigDecimal.ZERO, BetStatus.VOID, BetType.PRE));
			// odd zero (dado invalido): fora da implicita, sem divisao por zero; dentro dos somatorios
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(10),
					BigDecimal.ZERO, BigDecimal.valueOf(-10), BetStatus.LOST, BetType.PRE));
			// pendente: fora de tudo
			factBetRepository.save(pendingBet(houseId, sportId, marketId, BigDecimal.valueOf(500)));

			BetAggregate aggregate = factBetRepository.aggregateOverall(StatisticsFilter.none());

			assertThat(aggregate.impliedProbability()).isEqualByComparingTo("0.5625");
			assertThat(aggregate.decidedWithOddCount()).isEqualTo(2);
			assertThat(aggregate.profitSquaredSum()).isEqualByComparingTo("12825");
			assertThat(aggregate.stakeSquaredSum()).isEqualByComparingTo("13900");
			assertThat(aggregate.profitStakeSum()).isEqualByComparingTo("7850");

			List<SegmentedBetAggregate> bySport = factBetRepository.aggregateBySport(StatisticsFilter.none());
			assertThat(bySport).singleElement().satisfies(segment -> {
				assertThat(segment.aggregate().impliedProbability()).isEqualByComparingTo("0.5625");
				assertThat(segment.aggregate().profitStakeSum()).isEqualByComparingTo("7850");
			});
		}
	}

	@Test
	void shouldReturnNullImpliedProbabilityAndZeroSumsWhenThereIsNoSettledBet() {
		try (var _ = TenantContextScope.open(schema)) {
			BetAggregate aggregate = factBetRepository.aggregateOverall(StatisticsFilter.none());

			assertThat(aggregate.impliedProbability()).isNull();
			assertThat(aggregate.profitSquaredSum()).isZero();
			assertThat(aggregate.stakeSquaredSum()).isZero();
			assertThat(aggregate.profitStakeSum()).isZero();
		}
	}

	@Test
	void shouldAggregateByBetTypeWithExactlyTwoBuckets() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(2.0), BigDecimal.valueOf(100), BetStatus.WON, BetType.PRE));
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(1.8), BigDecimal.valueOf(-100), BetStatus.LOST, BetType.PRE));
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(1.5), BigDecimal.valueOf(50), BetStatus.WON, BetType.LIVE));
			factBetRepository.save(settledBetWithTypeAndOdd(houseId, sportId, marketId, BigDecimal.valueOf(100), null,
					BigDecimal.ZERO, BetStatus.VOID, null));

			var byBetType = factBetRepository.aggregateByBetType(StatisticsFilter.none());

			assertThat(byBetType).hasSize(2);
			SegmentedBetAggregate pre = byBetType.stream()
					.filter(segment -> segment.dimensionId().equals("PRE"))
					.findFirst()
					.orElseThrow();
			assertThat(pre.dimensionName()).isEqualTo("PRE");
			assertThat(pre.aggregate().settledCount()).isEqualTo(2);
			assertThat(pre.aggregate().totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(200));

			SegmentedBetAggregate live = byBetType.stream()
					.filter(segment -> segment.dimensionId().equals("LIVE"))
					.findFirst()
					.orElseThrow();
			assertThat(live.aggregate().settledCount()).isEqualTo(1);
		}
	}

	@Test
	void shouldAggregateByLeague() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			UUID leagueA = dimLeagueRepository.save(new DimLeague(UUID.randomUUID(), "League A")).id();
			UUID leagueB = dimLeagueRepository.save(new DimLeague(UUID.randomUUID(), "League B")).id();
			factBetRepository.save(settledBetForLeagueAndTipster(leagueA, null, houseId, sportId, marketId,
					BigDecimal.valueOf(100), BigDecimal.valueOf(50), true));
			factBetRepository.save(settledBetForLeagueAndTipster(leagueA, null, houseId, sportId, marketId,
					BigDecimal.valueOf(50), BigDecimal.valueOf(-50), false));
			factBetRepository.save(settledBetForLeagueAndTipster(leagueB, null, houseId, sportId, marketId,
					BigDecimal.valueOf(200), BigDecimal.valueOf(100), true));

			List<SegmentedBetAggregate> byLeague = factBetRepository.aggregateByLeague(StatisticsFilter.none());

			assertThat(byLeague).hasSize(2);
			SegmentedBetAggregate a = byLeague.stream()
					.filter(segment -> segment.dimensionId().equals(leagueA.toString()))
					.findFirst()
					.orElseThrow();
			assertThat(a.dimensionName()).isEqualTo("League A");
			assertThat(a.aggregate().settledCount()).isEqualTo(2);
			assertThat(a.aggregate().totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(150));
			SegmentedBetAggregate b = byLeague.stream()
					.filter(segment -> segment.dimensionId().equals(leagueB.toString()))
					.findFirst()
					.orElseThrow();
			assertThat(b.aggregate().settledCount()).isEqualTo(1);
		}
	}

	@Test
	void shouldAggregateByTipsterExcludingBetsWithoutTipster() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			UUID leagueId = newLeagueId();
			UUID tipsterId = dimTipsterRepository.save(new DimTipster(UUID.randomUUID(), "Tipster")).id();
			factBetRepository.save(settledBetForLeagueAndTipster(leagueId, tipsterId, houseId, sportId, marketId,
					BigDecimal.valueOf(100), BigDecimal.valueOf(50), true));
			factBetRepository.save(settledBetForLeagueAndTipster(leagueId, null, houseId, sportId, marketId,
					BigDecimal.valueOf(100), BigDecimal.valueOf(-100), false));

			List<SegmentedBetAggregate> byTipster = factBetRepository.aggregateByTipster(StatisticsFilter.none());

			assertThat(byTipster).hasSize(1);
			assertThat(byTipster.get(0).dimensionId()).isEqualTo(tipsterId.toString());
			assertThat(byTipster.get(0).dimensionName()).isEqualTo("Tipster");
			assertThat(byTipster.get(0).aggregate().settledCount()).isEqualTo(1);
			assertThat(byTipster.get(0).aggregate().totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(100));
		}
	}

	@Test
	void shouldAggregateByTeamCountingEachBetForBothTeams() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			UUID flamengo = dimTeamRepository.save(new DimTeam(UUID.randomUUID(), "Flamengo", sportId)).id();
			UUID vasco = dimTeamRepository.save(new DimTeam(UUID.randomUUID(), "Vasco", sportId)).id();
			factBetRepository.save(settledBetForTeams(flamengo, vasco, houseId, sportId, marketId,
					BigDecimal.valueOf(100), BigDecimal.valueOf(50), true));
			factBetRepository.save(settledBetForTeams(flamengo, null, houseId, sportId, marketId,
					BigDecimal.valueOf(40), BigDecimal.valueOf(-40), false));
			factBetRepository.save(settledBetForTeams(vasco, vasco, houseId, sportId, marketId,
					BigDecimal.valueOf(10), BigDecimal.valueOf(-10), false));
			factBetRepository.save(settledBetForTeams(null, null, houseId, sportId, marketId,
					BigDecimal.valueOf(500), BigDecimal.valueOf(500), true));
			factBetRepository.save(new FactBet(UUID.randomUUID(), newDateId(), newDateId(), houseId, sportId, newLeagueId(),
					marketId, null, flamengo, vasco, BigDecimal.valueOf(999), null, null, null, BetStatus.PENDING,
					null, 1));

			List<SegmentedBetAggregate> byTeam = factBetRepository.aggregateByTeam(StatisticsFilter.none());

			assertThat(byTeam).hasSize(2);
			SegmentedBetAggregate flamengoRow = byTeam.stream()
				.filter(row -> row.dimensionId().equals(flamengo.toString()))
				.findFirst()
				.orElseThrow();
			SegmentedBetAggregate vascoRow = byTeam.stream()
				.filter(row -> row.dimensionId().equals(vasco.toString()))
				.findFirst()
				.orElseThrow();
			assertThat(flamengoRow.dimensionName()).isEqualTo("Flamengo");
			assertThat(flamengoRow.aggregate().settledCount()).isEqualTo(2);
			assertThat(flamengoRow.aggregate().totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(140));
			assertThat(vascoRow.aggregate().settledCount()).isEqualTo(2);
			assertThat(vascoRow.aggregate().totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(110));
		}
	}

	@Test
	void shouldApplyTheDashboardFiltersToTheTeamSegment() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseA = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House A")).id();
			UUID houseB = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House B")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			UUID teamId = dimTeamRepository.save(new DimTeam(UUID.randomUUID(), "Team", sportId)).id();
			factBetRepository.save(settledBetForTeams(teamId, null, houseA, sportId, marketId,
					BigDecimal.valueOf(100), BigDecimal.valueOf(50), true));
			factBetRepository.save(settledBetForTeams(teamId, null, houseB, sportId, marketId,
					BigDecimal.valueOf(30), BigDecimal.valueOf(-30), false));

			List<SegmentedBetAggregate> byTeam = factBetRepository
				.aggregateByTeam(new StatisticsFilter(houseA, null, null, null, null, null, null));

			assertThat(byTeam).hasSize(1);
			assertThat(byTeam.get(0).aggregate().totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(100));
		}
	}

	@Test
	void shouldExcludeBetsOutsideTheFromToDateRange() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			int januaryDate = newDateId(15, 1, 2026);
			int marchDate = newDateId(15, 3, 2026);
			factBetRepository.save(settledBet(januaryDate, houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(50), true));
			factBetRepository.save(settledBet(marchDate, houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(-100), false));

			StatisticsFilter januaryOnly = new StatisticsFilter(null, null, null, null, null,
					java.time.LocalDate.of(2026, 1, 1), java.time.LocalDate.of(2026, 1, 31));
			BetAggregate aggregate = factBetRepository.aggregateOverall(januaryOnly);

			assertThat(aggregate.totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(100));
			assertThat(aggregate.settledCount()).isEqualTo(1);
			assertThat(aggregate.wonCount()).isEqualTo(1);
		}
	}

	@Test
	void shouldFilterThePeriodByTheSettlementDateNotThePlacementDate() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			int placedInJanuary = newDateId(31, 1, 2026);
			int settledInFebruary = newDateId(1, 2, 2026);
			factBetRepository.save(new FactBet(UUID.randomUUID(), placedInJanuary, settledInFebruary, houseId, sportId,
					newLeagueId(), marketId, null, null, null, BigDecimal.valueOf(100), null, BigDecimal.valueOf(50), true,
					BetStatus.WON, null, 1));

			StatisticsFilter january = new StatisticsFilter(null, null, null, null, null,
					java.time.LocalDate.of(2026, 1, 1), java.time.LocalDate.of(2026, 1, 31));
			StatisticsFilter february = new StatisticsFilter(null, null, null, null, null,
					java.time.LocalDate.of(2026, 2, 1), java.time.LocalDate.of(2026, 2, 28));

			assertThat(factBetRepository.aggregateOverall(january).settledCount()).isZero();
			assertThat(factBetRepository.aggregateOverall(february).settledCount()).isEqualTo(1);
			assertThat(factBetRepository.aggregateOverall(february).totalStaked())
					.isEqualByComparingTo(BigDecimal.valueOf(100));
		}
	}

	@Test
	void shouldAggregateByDayAsSparseArrayOrderedAscendingExcludingPendingOnlyDays() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			int day1 = newDateId(10, 6, 2026);
			int day3 = newDateId(12, 6, 2026);
			int pendingOnlyDay = newDateId(11, 6, 2026);
			factBetRepository.save(
					settledBet(day1, houseId, sportId, marketId, BigDecimal.valueOf(100), BigDecimal.valueOf(50), true));
			factBetRepository.save(
					settledBet(day1, houseId, sportId, marketId, BigDecimal.valueOf(50), BigDecimal.valueOf(-50), false));
			factBetRepository.save(
					settledBet(day3, houseId, sportId, marketId, BigDecimal.valueOf(200), BigDecimal.valueOf(100), true));
			factBetRepository.save(new FactBet(UUID.randomUUID(), pendingOnlyDay, pendingOnlyDay, houseId, sportId, newLeagueId(),
					marketId, null, null, null, BigDecimal.valueOf(999), null, null, null, BetStatus.PENDING, null, 1));

			List<DailyBetAggregate> daily = factBetRepository.aggregateByDay(StatisticsFilter.none());

			assertThat(daily).hasSize(2);
			assertThat(daily.get(0).date()).isEqualTo(java.time.LocalDate.of(2026, 6, 10));
			assertThat(daily.get(0).totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(150));
			assertThat(daily.get(0).netProfit()).isEqualByComparingTo(BigDecimal.ZERO);
			assertThat(daily.get(0).betCount()).isEqualTo(2);
			assertThat(daily.get(1).date()).isEqualTo(java.time.LocalDate.of(2026, 6, 12));
			assertThat(daily.get(1).totalStaked()).isEqualByComparingTo(BigDecimal.valueOf(200));
			assertThat(daily.get(1).betCount()).isEqualTo(1);
		}
	}

	@Test
	void shouldRestrictDailyAggregateToTheFromToRange() {
		try (var _ = TenantContextScope.open(schema)) {
			UUID houseId = dimBettingHouseRepository.save(new DimBettingHouse(UUID.randomUUID(), "House")).id();
			UUID sportId = dimSportRepository.save(new DimSport(UUID.randomUUID(), "Sport")).id();
			UUID marketId = dimMarketRepository.save(new DimMarket(UUID.randomUUID(), "Market")).id();
			int januaryDate = newDateId(15, 1, 2026);
			int marchDate = newDateId(15, 3, 2026);
			factBetRepository.save(settledBet(januaryDate, houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(50), true));
			factBetRepository.save(settledBet(marchDate, houseId, sportId, marketId, BigDecimal.valueOf(100),
					BigDecimal.valueOf(-100), false));

			StatisticsFilter januaryOnly = new StatisticsFilter(null, null, null, null, null,
					java.time.LocalDate.of(2026, 1, 1), java.time.LocalDate.of(2026, 1, 31));
			List<DailyBetAggregate> daily = factBetRepository.aggregateByDay(januaryOnly);

			assertThat(daily).hasSize(1);
			assertThat(daily.get(0).date()).isEqualTo(java.time.LocalDate.of(2026, 1, 15));
		}
	}

	@Test
	void shouldReturnEmptyDailyAggregateWhenNoSettledBetExists() {
		try (var _ = TenantContextScope.open(schema)) {
			List<DailyBetAggregate> daily = factBetRepository.aggregateByDay(StatisticsFilter.none());

			assertThat(daily).isEmpty();
		}
	}
}
