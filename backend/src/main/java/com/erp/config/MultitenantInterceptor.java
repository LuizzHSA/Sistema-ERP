package com.erp.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * Interceptor que extrai o tenant_id do header da requisição
 * e armazena no RequestContextHolder para uso durante o ciclo de vida
 * da requisição.
 *
 * Header esperado: X-Tenant-Id (ID numérico do tenant)
 * Alternativa: X-Tenant-Slug (slug do tenant)
 */
@Component
public class MultitenantInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(MultitenantInterceptor.class);

    public static final String TENANT_HEADER = "X-Tenant-Id";
    public static final String TENANT_SLUG_HEADER = "X-Tenant-Slug";

    private final MultitenantFilter multitenantFilter;

    public MultitenantInterceptor(MultitenantFilter multitenantFilter) {
        this.multitenantFilter = multitenantFilter;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
            HttpServletResponse response,
            Object handler) {

        // Ignorar endpoints públicos que não precisam de tenant
        String path = request.getRequestURI();
        if (path.startsWith("/actuator") || path.startsWith("/health")) {
            return true;
        }

        // Tentar extrair tenant ID do header
        String tenantIdHeader = request.getHeader(TENANT_HEADER);

        if (tenantIdHeader != null && !tenantIdHeader.isEmpty()) {
            try {
                Long tenantId = Long.parseLong(tenantIdHeader);

                // Armazena no contexto da requisição para acesso posterior
                TenantContext.setCurrentTenantId(tenantId);

                // Ativa o filtro do Hibernate
                multitenantFilter.enableTenantFilter(tenantId);

                log.debug("Tenant ID {} ativado para requisição: {}", tenantId, path);
            } catch (NumberFormatException e) {
                log.warn("Header {} inválido: {}", TENANT_HEADER, tenantIdHeader);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return false;
            }
        } else {
            log.warn("Requisição sem header {} para o path: {}", TENANT_HEADER, path);
            // Em produção, descomentar para bloquear requisições sem tenant:
            // response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            // return false;
        }

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            ModelAndView modelAndView) {
        // Não faz nada no pós-processamento
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception ex) {
        // Limpa o contexto do tenant após a requisição
        TenantContext.clear();
        multitenantFilter.disableTenantFilter();
    }
}
