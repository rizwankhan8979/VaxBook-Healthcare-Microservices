package VaccineApiGateway.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtils jwtUtils;

    // CATEGORY 1: PERMIT-ALL ENDPOINTS (No Token Check Required)
    private final List<String> permitAllEndpoints = Arrays.asList(
            "/user/register",
            "/user/registernormaluser",
            "/user/registeradminuser",
            "/user/login",
            "/user/get",
            "/user/delete",
            "/user/forgetotp",
            "/user/forgetpassword",
            "/user/update-vaccination-status",
            "/user/get-by-id",
            "/user/get-by-mobile",
            "/notification/sendotp",
            "/notification/verify-otp",
            "/notification/password-reset-success",
            "/notification/registermessage",
            "/notification/loginmessage",
            "/notification/appointmentmessage",
            "/notification/certificatemessage",
            "/vaccinecenter/getAll",
            "/vaccinecenter/get",
            "/doctor/getAll",
            "/doctor/get",
            "/doctor/center",
            "/vaccine/getAll",
            "/vaccine/get",
            "/certificate/view",
            "/certificate/download",
            "/certificate/generate",
            "/dose/take",
            "/dose/user",
            "/dose/mobile",
            "/dose/getAll",
            "/vial/get",
            "/appointment/book",
            "/appointment/getAll",
            "/appointment/get",
            "/appointment/delete",
            "/api/payment/create-order",
            "/api/payment/update-order",
            "/actuator"
    );

    // CATEGORY 2: EXPLICIT USER ENDPOINTS (Requires ROLE_USER or ROLE_ADMIN)
    private final List<String> userEndpoints = Arrays.asList(
            "/user/profile",
            "/appointment/my-bookings",
            "/appointment/cancel",
            "/dose/take",
            "/dose/user",
            "/dose/mobile",
            "/certificate/generate",
            "/api/payment/create-order",
            "/api/payment/update-order"
    );

    // CATEGORY 3: EXPLICIT ADMIN ENDPOINTS (Requires ROLE_ADMIN in Token)
    private final List<String> adminOnlyEndpoints = Arrays.asList(
            "/user/update-vaccination-status",
            "/vaccinecenter/add",
            "/vaccinecenter/update",
            "/vaccinecenter/delete",
            "/doctor/add",
            "/doctor/update",
            "/doctor/delete",
            "/vaccine/add",
            "/vial/add",
            "/vial/get",
            "/vial/consumeDose",
            "/appointment/all",
            "/dose/getAll"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 0. Allow OPTIONS Preflight Requests
        if (request.getMethod() == org.springframework.http.HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        // 1. Check if Endpoint is PERMIT-ALL
        boolean isPermitAll = permitAllEndpoints.stream().anyMatch(path::startsWith);
        if (isPermitAll) {
            return chain.filter(exchange); // Allow request immediately without token check
        }

        // 2. Check Authorization Header for Secured Endpoints
        if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
            return onError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onError(exchange, "Invalid Authorization Header Format", HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);

        // 3. Validate Token Signature & Expiration
        if (!jwtUtils.validateToken(token)) {
            return onError(exchange, "Invalid or Expired JWT Token", HttpStatus.UNAUTHORIZED);
        }

        // 4. Extract User Claims & Roles from Token
        String username = jwtUtils.extractUsername(token);
        List<String> roles = jwtUtils.extractRoles(token);

        // 5A. Check Category 3 ADMIN Role Authorization
        boolean isAdminEndpoint = adminOnlyEndpoints.stream().anyMatch(path::startsWith);
        if (isAdminEndpoint) {
            boolean hasAdminRole = roles != null && roles.stream().anyMatch(role -> role.equalsIgnoreCase("ROLE_ADMIN"));
            if (!hasAdminRole) {
                return onError(exchange, "Access Denied: Admin Privilege Required", HttpStatus.FORBIDDEN);
            }
        }

        // 5B. Check Category 2 USER Role Authorization
        boolean isUserEndpoint = userEndpoints.stream().anyMatch(path::startsWith);
        if (isUserEndpoint) {
            boolean hasUserRole = roles != null && roles.stream().anyMatch(role -> 
                    role.equalsIgnoreCase("ROLE_USER") || role.equalsIgnoreCase("ROLE_ADMIN"));
            if (!hasUserRole) {
                return onError(exchange, "Access Denied: User Privilege Required", HttpStatus.FORBIDDEN);
            }
        }

        // 6. Forward User Details in Headers to Downstream Microservices
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Email", username != null ? username : "")
                .header("X-User-Role", roles != null && !roles.isEmpty() ? roles.get(0) : "ROLE_USER")
                .build();

        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    private Mono<Void> onError(ServerWebExchange exchange, String errMessage, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        System.out.println("API Gateway Security Alert [" + status.value() + "]: " + errMessage);
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return -1; // High priority filter execution
    }
}
