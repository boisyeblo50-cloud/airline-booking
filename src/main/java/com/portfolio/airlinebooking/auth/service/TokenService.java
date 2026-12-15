package com.portfolio.airlinebooking.auth.service;

import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import com.portfolio.airlinebooking.common.security.JwtProperties;
import com.portfolio.airlinebooking.user.entity.User;

@Service // Dipakai LoginService untuk membuat JWT
public class TokenService {

    private final JwtEncoder encoder;  // Dari SecurityConfig
    private final JwtProperties props; // Dari application.yml

    public TokenService(JwtEncoder encoder, JwtProperties props) {
        this.encoder = encoder;
        this.props = props;
    }

    public String createAccessToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("airline-booking")
                .subject(user.getId().toString()) // Pemilik token
                .issuedAt(now)
                .expiresAt(now.plus(props.ttl())) // Masa berlaku
                .claim("role", user.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long expiresInSeconds() { return props.ttl().toSeconds(); }
}