package com.jodo.user.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;

/**
 * Global OpenAPI / Swagger configuration.
 *
 * ✔ Enhanced metadata
 * ✔ Runs on port 8086
 * ✔ Authorization OPTIONAL (future-ready)
 * ✔ No JWT enforcement yet
 */
@OpenAPIDefinition(
    info = @Info(
        title = "User Service API",
        version = "v1",
        description = """
            User Service APIs for:
            - User registration
            - Profile management
            - Blocking & deletion

            🔓 Authentication is OPTIONAL for now.
            🔐 JWT support will be enabled in future versions.
            """,
        contact = @Contact(
            name = "Jodo Dev Team",
            email = "support@jodo.com"
        ),
        license = @License(
            name = "Apache License 2.0",
            url = "https://www.apache.org/licenses/LICENSE-2.0"
        )
    ),
    servers = {
        @Server(
            url = "http://localhost:8086",
            description = "Local Development Server"
        )
    }
)

/**
 * Security scheme is DEFINED but NOT REQUIRED.
 * This makes authorization optional.
 */
@SecurityScheme(
    name = "bearerAuth",
    description = """
        Optional JWT Authorization.
        Format: Bearer <token>

        NOTE:
        - Not enforced currently
        - Will be enabled in future
        """,
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
