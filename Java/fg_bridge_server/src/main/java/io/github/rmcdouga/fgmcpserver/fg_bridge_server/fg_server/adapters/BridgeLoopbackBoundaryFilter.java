package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.adapters;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
class BridgeLoopbackBoundaryFilter extends OncePerRequestFilter {
	private static final String LOOPBACK_REJECTION = "{\"ok\": false, \"error\": \"Only direct loopback clients are accepted\"}";

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !request.getRequestURI().startsWith("/bridge/");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String expectedHost = "127.0.0.1:" + request.getLocalPort();
		String hostHeader = request.getHeader("Host");
		String originHeader = request.getHeader("Origin");
		if (!expectedHost.equals(hostHeader) || originHeader != null) {
			response.setStatus(HttpServletResponse.SC_FORBIDDEN);
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			response.setCharacterEncoding(StandardCharsets.UTF_8.name());
			response.getWriter().write(LOOPBACK_REJECTION);
			return;
		}
		filterChain.doFilter(request, response);
	}
}
