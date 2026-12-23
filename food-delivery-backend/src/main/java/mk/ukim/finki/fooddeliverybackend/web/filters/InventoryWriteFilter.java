package mk.ukim.finki.fooddeliverybackend.web.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Single-process demo. Hold a fair lock through the service's transaction commit.
 * The order GET also creates missing orders. Catalog reads remain concurrent.
 * Do not run multiple replicas with this gate.
 */
@Component
public class InventoryWriteFilter extends OncePerRequestFilter {
    private final ReentrantLock writers = new ReentrantLock(true);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "GET".equals(request.getMethod()) && !request.getRequestURI().startsWith("/api/orders/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        writers.lock();
        try {
            chain.doFilter(request, response);
        } finally {
            writers.unlock();
        }
    }
}
