package com.erp.config;

import jakarta.persistence.EntityManager;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.springframework.stereotype.Component;

/**
 * Filtro do Hibernate para aplicar automaticamente o tenant_id
 * em todas as consultas (queries) das entidades que implementam
 * o filtro "@Filter(name = "tenantFilter")".
 *
 * Exemplo de uso na entidade:
 * 
 * @Entity
 * @FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId",
 *                 type = Long.class))
 * @Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
 *              public class Product { ... }
 */
@Component
public class MultitenantFilter {

    private final EntityManager entityManager;

    public MultitenantFilter(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Ativa o filtro de tenant com o ID fornecido.
     *
     * @param tenantId ID do tenant a ser aplicado no filtro
     */
    public void enableTenantFilter(Long tenantId) {
        Session session = entityManager.unwrap(Session.class);

        Filter filter = session.enableFilter("tenantFilter");
        filter.setParameter("tenantId", tenantId);
    }

    /**
     * Desativa o filtro de tenant.
     */
    public void disableTenantFilter() {
        Session session = entityManager.unwrap(Session.class);
        session.disableFilter("tenantFilter");
    }
}
