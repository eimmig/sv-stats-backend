package com.stakevault.betting.stats.domain.port.out;

import com.stakevault.betting.stats.domain.model.TenantSchemaName;

public interface TenantSchemaGateway {

	boolean exists(TenantSchemaName schema);

	void createAndMigrate(TenantSchemaName schema);

	void migrateExistingOnly(TenantSchemaName schema);

	/** Apaga o schema da organizacao e o que esta instancia guarda dele em memoria (epic-065). Nao falha sem schema. */
	void drop(TenantSchemaName schema);
}
