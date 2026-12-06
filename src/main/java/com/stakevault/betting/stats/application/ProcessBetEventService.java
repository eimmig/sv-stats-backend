package com.stakevault.betting.stats.application;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.stakevault.betting.stats.domain.model.BetStatus;
import com.stakevault.betting.stats.domain.model.BetType;
import com.stakevault.betting.stats.domain.model.FactBet;
import com.stakevault.betting.stats.domain.model.ProcessedEvent;
import com.stakevault.betting.stats.domain.port.in.BetCreatedEvent;
import com.stakevault.betting.stats.domain.port.in.BetSettledEvent;
import com.stakevault.betting.stats.domain.port.in.ProcessBetEventUseCase;
import com.stakevault.betting.stats.domain.port.out.FactBetRepository;
import com.stakevault.betting.stats.domain.port.out.MetricsCacheRepository;
import com.stakevault.betting.stats.domain.port.out.ProcessedEventRepository;

@Service
public class ProcessBetEventService implements ProcessBetEventUseCase {

	private final FactBetRepository factBetRepository;
	private final ProcessedEventRepository processedEventRepository;
	private final DimensionResolver dimensionResolver;
	private final MetricsCacheRepository metricsCacheRepository;

	public ProcessBetEventService(FactBetRepository factBetRepository,
			ProcessedEventRepository processedEventRepository, DimensionResolver dimensionResolver,
			MetricsCacheRepository metricsCacheRepository) {
		this.factBetRepository = factBetRepository;
		this.processedEventRepository = processedEventRepository;
		this.dimensionResolver = dimensionResolver;
		this.metricsCacheRepository = metricsCacheRepository;
	}

	@Override
	@Transactional
	public void processCreated(UUID eventId, BetCreatedEvent event) {
		if (processedEventRepository.existsByEventId(eventId)) {
			return;
		}

		Optional<FactBet> existing = factBetRepository.findById(event.betId());
		if (existing.isEmpty() && factBetRepository.insertIfAbsent(pendingFactBet(event))) {
			markProcessed(eventId);
			return;
		}

		FactBet current = existing.orElseGet(() -> factBetRepository.findById(event.betId()).orElseThrow());
		if (current.status() == BetStatus.PENDING) {
			factBetRepository.save(pendingFactBet(event));
		} else if (current.betType() == null) {
			completeFactBetSettledBeforeCreated(current, event);
		}

		markProcessed(eventId);
	}

	private FactBet pendingFactBet(BetCreatedEvent event) {
		int placedDateKey = dimensionResolver.resolveDate(event.betDate());
		UUID bettingHouseId = dimensionResolver.resolveBettingHouse(event.bettingHouseId(), event.bettingHouseName());
		UUID sportId = dimensionResolver.resolveSport(event.sportId(), event.sportName());
		UUID leagueId = dimensionResolver.resolveLeague(event.leagueId(), event.leagueName());
		UUID marketId = dimensionResolver.resolveMarket(event.marketId(), event.marketName());
		UUID tipsterId = dimensionResolver.resolveTipster(event.tipsterId(), event.tipsterName());
		UUID team1Id = dimensionResolver.resolveTeam(event.team1Id(), event.team1(), sportId);
		UUID team2Id = dimensionResolver.resolveTeam(event.team2Id(), event.team2(), sportId);

		return new FactBet(event.betId(), placedDateKey, null, bettingHouseId, sportId, leagueId, marketId, tipsterId,
				team1Id, team2Id, event.stake(), event.odd(), null, null, BetStatus.PENDING, event.betType(), 1);
	}

	private void completeFactBetSettledBeforeCreated(FactBet settled, BetCreatedEvent event) {
		int placedDateKey = dimensionResolver.resolveDate(event.betDate());
		UUID team1Id = settled.team1Id() != null ? settled.team1Id()
				: dimensionResolver.resolveTeam(event.team1Id(), event.team1(), settled.sportId());
		UUID team2Id = settled.team2Id() != null ? settled.team2Id()
				: dimensionResolver.resolveTeam(event.team2Id(), event.team2(), settled.sportId());
		factBetRepository.save(new FactBet(settled.id(), placedDateKey, settled.settledDateKey(),
				settled.bettingHouseId(), settled.sportId(),
				settled.leagueId(), settled.marketId(), settled.tipsterId(), team1Id, team2Id, settled.stake(),
				settled.odd(), settled.profit(), settled.isWin(), settled.status(), event.betType(),
				settled.betCount()));
		evictMetricsFor(settled.settledDateKey());
	}

	@Override
	@Transactional
	public void processSettled(UUID eventId, BetSettledEvent event) {
		if (processedEventRepository.existsByEventId(eventId)) {
			return;
		}

		Optional<FactBet> existing = factBetRepository.findById(event.betId());
		FactBet settled = settledFactBet(event, existing);
		if (existing.isEmpty() && !factBetRepository.insertIfAbsent(settled)) {
			Optional<FactBet> concurrent = factBetRepository.findById(event.betId());
			factBetRepository.save(settledFactBet(event, concurrent));
		} else if (existing.isPresent()) {
			factBetRepository.save(settled);
		}
		evictMetricsFor(settled.settledDateKey());
		existing.map(FactBet::settledDateKey)
				.filter(previous -> previous / 100 != settled.settledDateKey() / 100)
				.ifPresent(this::evictMetricsFor);

		markProcessed(eventId);
	}

	private FactBet settledFactBet(BetSettledEvent event, Optional<FactBet> existing) {
		Integer placedDateKey = existing.map(FactBet::placedDateKey).orElse(null);
		int settledDateKey = dimensionResolver.resolveDate(event.settledAt());
		BetType betType = existing.map(FactBet::betType).orElse(null);
		UUID bettingHouseId = dimensionResolver.resolveBettingHouse(event.bettingHouseId(), event.bettingHouseName());
		UUID sportId = dimensionResolver.resolveSport(event.sportId(), event.sportName());
		UUID leagueId = dimensionResolver.resolveLeague(event.leagueId(), event.leagueName());
		UUID marketId = dimensionResolver.resolveMarket(event.marketId(), event.marketName());
		UUID tipsterId = dimensionResolver.resolveTipster(event.tipsterId(), event.tipsterName());
		UUID team1Id = event.team1Name() != null ? dimensionResolver.resolveTeam(event.team1Id(), event.team1Name(), sportId)
				: existing.map(FactBet::team1Id).orElse(null);
		UUID team2Id = event.team2Name() != null ? dimensionResolver.resolveTeam(event.team2Id(), event.team2Name(), sportId)
				: existing.map(FactBet::team2Id).orElse(null);

		return new FactBet(event.betId(), placedDateKey, settledDateKey, bettingHouseId, sportId, leagueId, marketId,
				tipsterId, team1Id, team2Id, event.stake(), event.odd(), event.profit(), event.status() == BetStatus.WON,
				event.status(), betType, 1);
	}

	private void evictMetricsFor(int dateKey) {
		evictMetricsFor(dateKey / 10_000, dateKey / 100 % 100);
	}

	private void evictMetricsFor(int year, int month) {
		Runnable eviction = () -> metricsCacheRepository.evict(year, month);
		if (!TransactionSynchronizationManager.isSynchronizationActive()) {
			eviction.run();
			return;
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				eviction.run();
			}
		});
	}

	private void markProcessed(UUID eventId) {
		processedEventRepository.save(new ProcessedEvent(UUID.randomUUID(), eventId, Instant.now()));
	}
}
