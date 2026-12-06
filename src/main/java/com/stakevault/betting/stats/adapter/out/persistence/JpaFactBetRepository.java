package com.stakevault.betting.stats.adapter.out.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.stakevault.betting.stats.domain.model.BetAggregate;
import com.stakevault.betting.stats.domain.model.BetStatus;
import com.stakevault.betting.stats.domain.model.BetType;
import com.stakevault.betting.stats.domain.model.DailyBetAggregate;
import com.stakevault.betting.stats.domain.model.DimDate;
import com.stakevault.betting.stats.domain.model.FactBet;
import com.stakevault.betting.stats.domain.model.MonthlyBetAggregate;
import com.stakevault.betting.stats.domain.model.SearchAggregate;
import com.stakevault.betting.stats.domain.model.SegmentedBetAggregate;
import com.stakevault.betting.stats.domain.model.SettledBetPoint;
import com.stakevault.betting.stats.domain.model.StatisticsFilter;
import com.stakevault.betting.stats.domain.model.StatisticsSearchFilter;
import com.stakevault.betting.stats.domain.port.out.FactBetRepository;

@Repository
public class JpaFactBetRepository implements FactBetRepository {

	private static final LocalDate MIN_DATE = LocalDate.of(1900, 1, 1);
	private static final LocalDate MAX_DATE = LocalDate.of(2999, 12, 31);
	private static final BetStatusAttributeConverter STATUS_CONVERTER = new BetStatusAttributeConverter();
	private static final BetTypeAttributeConverter BET_TYPE_CONVERTER = new BetTypeAttributeConverter();

	private final FactBetSpringDataRepository jpaRepository;

	public JpaFactBetRepository(FactBetSpringDataRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	public FactBet save(FactBet factBet) {
		FactBetJpaEntity entity = jpaRepository.findById(factBet.id())
				.map(existing -> {
					existing.applyFrom(factBet);
					return existing;
				})
				.orElseGet(() -> new FactBetJpaEntity(factBet));
		return toDomain(jpaRepository.save(entity));
	}

	@Override
	public boolean insertIfAbsent(FactBet factBet) {
		return jpaRepository.insertIfAbsent(new NewFactBetRow(factBet.id(), factBet.placedDateKey(), factBet.settledDateKey(),
				factBet.bettingHouseId(), factBet.sportId(), factBet.leagueId(), factBet.marketId(),
				factBet.tipsterId(), factBet.team1Id(), factBet.team2Id(), factBet.stake(), factBet.odd(),
				factBet.profit(), factBet.isWin(), STATUS_CONVERTER.convertToDatabaseColumn(factBet.status()),
				BET_TYPE_CONVERTER.convertToDatabaseColumn(factBet.betType()), factBet.betCount())) > 0;
	}

	@Override
	public Optional<FactBet> findById(UUID id) {
		return jpaRepository.findById(id).map(JpaFactBetRepository::toDomain);
	}

	@Override
	public BetAggregate aggregateOverall(StatisticsFilter filter) {
		return toAggregate(jpaRepository.aggregateOverall(BetStatus.PENDING, BetStatus.LOST, BetStatus.VOID,
				BetType.PRE, BetType.LIVE, resolve(filter)));
	}

	@Override
	public List<SegmentedBetAggregate> aggregateBySport(StatisticsFilter filter) {
		return toSegments(jpaRepository.aggregateBySport(BetStatus.PENDING, BetStatus.LOST, BetStatus.VOID, BetType.PRE,
						BetType.LIVE, resolve(filter)));
	}

	@Override
	public List<SegmentedBetAggregate> aggregateByMarket(StatisticsFilter filter) {
		return toSegments(jpaRepository.aggregateByMarket(BetStatus.PENDING, BetStatus.LOST, BetStatus.VOID, BetType.PRE,
						BetType.LIVE, resolve(filter)));
	}

	@Override
	public List<SegmentedBetAggregate> aggregateByBettingHouse(StatisticsFilter filter) {
		return toSegments(jpaRepository.aggregateByBettingHouse(BetStatus.PENDING, BetStatus.LOST, BetStatus.VOID,
						BetType.PRE, BetType.LIVE, resolve(filter)));
	}

	@Override
	public List<SegmentedBetAggregate> aggregateByLeague(StatisticsFilter filter) {
		return toSegments(jpaRepository.aggregateByLeague(BetStatus.PENDING, BetStatus.LOST, BetStatus.VOID, BetType.PRE,
						BetType.LIVE, resolve(filter)));
	}

	@Override
	public List<SegmentedBetAggregate> aggregateByTipster(StatisticsFilter filter) {
		return toSegments(jpaRepository.aggregateByTipster(BetStatus.PENDING, BetStatus.LOST, BetStatus.VOID, BetType.PRE,
						BetType.LIVE, resolve(filter)));
	}

	@Override
	public List<SegmentedBetAggregate> aggregateByTeam(StatisticsFilter filter) {
		return toSegments(jpaRepository.aggregateByTeam(BetStatus.PENDING, BetStatus.LOST, BetStatus.VOID, BetType.PRE,
						BetType.LIVE, resolve(filter)));
	}

	@Override
	public List<MonthlyBetAggregate> aggregateByMonth(StatisticsFilter filter) {
		List<? extends MonthlyAggregateProjection> months = jpaRepository.aggregateByMonth(BetStatus.PENDING, BetStatus.LOST, BetStatus.VOID, BetType.PRE,
						BetType.LIVE, resolve(filter));
		// O grafico usa a ordem da lista; sem ordenar, uma agregacao por hash no banco devolve os meses fora de ordem.
		return months.stream()
				.sorted(Comparator.comparingInt(MonthlyAggregateProjection::getYear)
						.thenComparingInt(MonthlyAggregateProjection::getMonth))
				.map(projection -> new MonthlyBetAggregate(projection.getYear(), projection.getMonth(),
						toAggregate(projection)))
				.toList();
	}

	@Override
	public List<SegmentedBetAggregate> aggregateByBetType(StatisticsFilter filter) {
		List<? extends BetTypeAggregateProjection> betTypes = jpaRepository.aggregateByBetType(BetStatus.PENDING, BetStatus.LOST, BetStatus.VOID, BetType.PRE,
						BetType.LIVE, resolve(filter));
		return betTypes.stream()
				.map(JpaFactBetRepository::toBetTypeSegment)
				.toList();
	}

	private static List<SegmentedBetAggregate> toSegments(List<SegmentedAggregateProjection> projections) {
		return projections.stream()
				.map(JpaFactBetRepository::toSegment)
				.toList();
	}

	@Override
	public List<DailyBetAggregate> aggregateByDay(StatisticsFilter filter) {
		return jpaRepository.aggregateByDay(BetStatus.PENDING, resolve(filter))
				.stream()
				.map(JpaFactBetRepository::toDailyAggregate)
				.toList();
	}

	@Override
	public SearchAggregate aggregateForSearch(StatisticsSearchFilter filter) {
		AggregateWithOddProjection projection = jpaRepository.aggregateForSearch(BetStatus.PENDING, BetStatus.LOST,
				resolve(filter));
		BigDecimal totalStaked = projection.getTotalStaked() != null ? projection.getTotalStaked() : BigDecimal.ZERO;
		BigDecimal netProfit = projection.getNetProfit() != null ? projection.getNetProfit() : BigDecimal.ZERO;
		long wonCount = projection.getWonCount() != null ? projection.getWonCount() : 0L;
		long lostCount = projection.getLostCount() != null ? projection.getLostCount() : 0L;
		long settledCount = projection.getSettledCount() != null ? projection.getSettledCount() : 0L;
		return new SearchAggregate(totalStaked, netProfit, wonCount, lostCount, settledCount, projection.getAvgOdd());
	}

	@Override
	public List<SettledBetPoint> findOrderedSettledProfits(StatisticsSearchFilter filter) {
		return jpaRepository.findOrderedSettledProfits(BetStatus.PENDING, resolve(filter))
				.stream()
				.map(projection -> new SettledBetPoint(projection.getDate(), projection.getProfit()))
				.toList();
	}

	private static FactBet toDomain(FactBetJpaEntity entity) {
		return new FactBet(entity.getId(), entity.getPlacedDateKey(), entity.getSettledDateKey(), entity.getBettingHouseId(), entity.getSportId(),
				entity.getLeagueId(), entity.getMarketId(), entity.getTipsterId(), entity.getTeam1Id(),
				entity.getTeam2Id(), entity.getStake(), entity.getOdd(), entity.getProfit(), entity.getIsWin(),
				entity.getStatus(), entity.getBetType(), entity.getBetCount());
	}

	private static BetAggregate toAggregate(AggregateProjection projection) {
		BigDecimal totalStaked = projection.getTotalStaked() != null ? projection.getTotalStaked() : BigDecimal.ZERO;
		BigDecimal netProfit = projection.getNetProfit() != null ? projection.getNetProfit() : BigDecimal.ZERO;
		long wonCount = projection.getWonCount() != null ? projection.getWonCount() : 0L;
		long lostCount = projection.getLostCount() != null ? projection.getLostCount() : 0L;
		long voidCount = projection.getVoidCount() != null ? projection.getVoidCount() : 0L;
		long preCount = projection.getPreCount() != null ? projection.getPreCount() : 0L;
		long liveCount = projection.getLiveCount() != null ? projection.getLiveCount() : 0L;
		long settledCount = projection.getSettledCount() != null ? projection.getSettledCount() : 0L;
		return new BetAggregate(totalStaked, netProfit, wonCount, lostCount, voidCount, preCount, liveCount,
				projection.getAvgOdd(), settledCount, projection.getImpliedProbability(),
				projection.getDecidedWithOddCount() != null ? projection.getDecidedWithOddCount() : 0L,
				orZero(projection.getProfitSquaredSum()), orZero(projection.getStakeSquaredSum()),
				orZero(projection.getProfitStakeSum()));
	}

	private static BigDecimal orZero(BigDecimal value) {
		return value != null ? value : BigDecimal.ZERO;
	}

	private static SegmentedBetAggregate toSegment(SegmentedAggregateProjection projection) {
		return new SegmentedBetAggregate(projection.getDimensionId().toString(), projection.getDimensionName(),
				toAggregate(projection));
	}

	private static DailyBetAggregate toDailyAggregate(DailyAggregateProjection projection) {
		BigDecimal totalStaked = projection.getTotalStaked() != null ? projection.getTotalStaked() : BigDecimal.ZERO;
		BigDecimal netProfit = projection.getNetProfit() != null ? projection.getNetProfit() : BigDecimal.ZERO;
		long betCount = projection.getBetCount() != null ? projection.getBetCount() : 0L;
		return new DailyBetAggregate(projection.getDate(), totalStaked, netProfit, betCount);
	}

	private static SegmentedBetAggregate toBetTypeSegment(BetTypeAggregateProjection projection) {
		return new SegmentedBetAggregate(projection.getBetType().name(), projection.getBetType().name(),
				toAggregate(projection));
	}

	private static LocalDate from(StatisticsFilter filter) {
		return filter.from() != null ? filter.from() : MIN_DATE;
	}

	private static LocalDate to(StatisticsFilter filter) {
		return filter.to() != null ? filter.to() : MAX_DATE;
	}

	private static ResolvedStatisticsFilter resolve(StatisticsFilter filter) {
		return new ResolvedStatisticsFilter(filter.bettingHouseId(), filter.sportId(), filter.leagueId(),
				filter.marketId(), filter.tipsterId(), DimDate.keyOf(from(filter)), DimDate.keyOf(to(filter)));
	}

	private static LocalDate from(StatisticsSearchFilter filter) {
		return filter.from() != null ? filter.from() : MIN_DATE;
	}

	private static LocalDate to(StatisticsSearchFilter filter) {
		return filter.to() != null ? filter.to() : MAX_DATE;
	}

	private static ResolvedStatisticsSearchFilter resolve(StatisticsSearchFilter filter) {
		return new ResolvedStatisticsSearchFilter(filter.sportId(), filter.leagueId(), filter.teamId(),
				filter.bettingHouseId(), filter.marketId(), filter.tipsterId(), DimDate.keyOf(from(filter)), DimDate.keyOf(to(filter)),
				filter.betType());
	}
}
