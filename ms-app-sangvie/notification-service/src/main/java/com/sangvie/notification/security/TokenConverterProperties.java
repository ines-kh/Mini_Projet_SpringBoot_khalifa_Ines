package com.sangvie.notification.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Propriétés token.converter.* lues dans la configuration (TP5). */
@Getter @Setter
@ConfigurationProperties(prefix = "token.converter")
public class TokenConverterProperties {
    /** Client Keycloak dont on lit les rôles. */
    private String resourceId;
    /** Claim du jeton utilisé comme nom d'utilisateur. */
    private String principalAttribute;
}
