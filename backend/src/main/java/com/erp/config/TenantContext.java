package com.erp.config;

/**
 * Contexto thread-local para armazenar o ID do tenant
 * ativo durante o ciclo de vida de uma requisição.
 *
 * Utiliza Virtual Threads (Java 21) para garantir isolamento
 * entre requisições de diferentes tenants em cenários de alta concorrência.
 */
public class TenantContext {

    private static final ThreadLocal<Long> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {
        // Classe utilitária - construtor privado
    }

    /**
     * Define o ID do tenant para o escopo atual (thread).
     *
     * @param tenantId ID do tenant
     */
    public static void setCurrentTenantId(Long tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    /**
     * Retorna o ID do tenant ativo na thread atual.
     *
     * @return ID do tenant ou null se não definido
     */
    public static Long getCurrentTenantId() {
        return CURRENT_TENANT.get();
    }

    /**
     * Limpa o contexto do tenant da thread atual.
     * Deve ser chamado no final do processamento da requisição.
     */
    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
