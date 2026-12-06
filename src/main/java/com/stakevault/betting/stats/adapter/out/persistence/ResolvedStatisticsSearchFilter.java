package com.stakevault.betting.stats.adapter.out.persistence;

import java.util.UUID;

import com.stakevault.betting.stats.domain.model.BetType;

record ResolvedStatisticsSearchFilter(UUID sportId, UUID leagueId, UUID teamId, UUID bettingHouseId, UUID marketId,
		UUID tipsterId, int fromKey, int toKey, BetType betType) {
}
