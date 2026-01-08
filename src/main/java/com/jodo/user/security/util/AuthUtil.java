package com.jodo.user.security.util;

import java.security.Key;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.SecretKey;
import com.google.gson.Gson;
import com.jodo.user.security.filters.CustomUserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.util.concurrent.TimeUnit;

@Component
public class AuthUtil {
    private static final Logger logger = LoggerFactory.getLogger(AuthUtil.class);
    private static final long DEFAULT_EXPIRATION = TimeUnit.MINUTES.toMillis(15);
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private static String jwtSecrete = null;

    @PostConstruct
    private void init() {
        jwtSecrete =
//				"D75451ABAEF6820A42AF5D6C33722A9DB9288B61863CF22B2B4F5BBD3677DD847B97F3AEBFE2BAAC111ECBF1033256"
//				+ "39EE21E48025DD640109118257EAAD78B5";
//		 generateHS512SecretKey();
//				generateRandomString(128);
                generateRandomKey(256);

        logger.info("Application started successfully. JWT Secret Key (base64): {}", jwtSecrete);
        System.out.println("🔐 Copy this Base64 JWT Secret and paste it into jwt.io for verification:");
        System.out.println(jwtSecrete);
    }

    public static String generateRandomKey(int numBytes) {
        byte[] keyBytes = new byte[numBytes];
        new SecureRandom().nextBytes(keyBytes);
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    public static String generateRandomString(int length) {
        if (length <= 0) throw new IllegalArgumentException("Length must be positive");
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(CHARACTERS.length());
            sb.append(CHARACTERS.charAt(index));
        }
        return sb.toString();
    }

    private static String generateHS512SecretKey() {
        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS512);
        return Base64.getEncoder().encodeToString(key.getEncoded());
    }

    private void validateJwtToken(String jwtToken) {
        if (jwtToken == null || jwtToken.trim().isEmpty()) {
            throw new JwtException("Invalid Authorization key: Token is null or empty.");
        }
        try {
            Jwts.parser().verifyWith((SecretKey) getSigningKey()).build().parseSignedClaims(jwtToken);
        } catch (MalformedJwtException e) {
            throw new JwtException("Malformed Authorization key: Invalid JWT token.");
        } catch (ExpiredJwtException e) {
            throw new JwtException("Expired Authorization key: JWT token has expired.");
        } catch (UnsupportedJwtException e) {
            throw new JwtException("Unsupported Authorization key: JWT token type is unsupported.");
        } catch (SecurityException e) {
            throw new JwtException("Invalid Authorization key: Signature validation failed.");
        } catch (IllegalArgumentException e) {
            throw new JwtException("Malformed Authorization key: JWT claims string is empty.");
        } catch (Exception e) {
            throw new JwtException("Malformed Authorization key: Invalid JWT token.");
        }
    }

    public String extractTokenFromHeader(String bearerToken) {
        bearerToken.trim();
        if (bearerToken != null) {
            if (bearerToken.startsWith("Bearer ")) {
                return bearerToken.substring(7);
            }
        }
        return null;
    }

    private Key getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(jwtSecrete);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(Map<String, Object> claims, String subject, long expirationTimeMillis) {
        try {
            return Jwts.builder().claims(claims).subject(subject).issuedAt(new Date())
                    .expiration(Date.from(Instant.now().plusMillis(expirationTimeMillis))).signWith(getSigningKey())
                    .compact();
        } catch (JwtException e) {
            logger.error("Error generating JWT token: {}", e.getMessage());
            throw new RuntimeException("Failed to generate JWT token", e);
        }
    }


    public String generateToken(Map<String, Object> claims, String subject){
        return generateToken(claims, subject, DEFAULT_EXPIRATION);
    }

    public String extractClaim(String token, String claimKey) {
        return (String) parseToken(token)
                .get(claimKey);
    }


    public Claims parseToken(String jwtToken) {
        validateJwtToken(jwtToken);
        try {
            return Jwts.parser().verifyWith((SecretKey) getSigningKey()).build().parseSignedClaims(jwtToken)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            logger.warn("Token expired: {}", e.getMessage());
            throw new RuntimeException("Expired JWT token");
        } catch (JwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
            throw new RuntimeException("Invalid JWT token");
        }
    }

    public String getUsernameFromToken(String jwtToken) {
        return parseToken(jwtToken).getSubject();
    }

    public Map<String, Object> getClaims(String jwtToken) {
        Map<String, Object> claimsMap = new HashMap<>();
        Claims claims = parseToken(jwtToken);
        claimsMap.putAll(claims);
        return claimsMap;
    }

    public boolean isTokenvalid(String token)  {
        return parseToken(token).getExpiration().after(new Date());
    }

    public boolean isTokenExpired(String jwtToken) {
        return parseToken(jwtToken).getExpiration().before(new Date());
    }

    public Date getIssuedAtDate(String jwtToken) {
        return parseToken(jwtToken).getIssuedAt();
    }

    public Date getTokenExpiry(String token) {
        return parseToken(token).getExpiration();
    }

    public String getClaimsAsJson(String token) {
        return new Gson().toJson(parseToken(token));
    }
    public long getTokenRemainingSeconds(String jwtToken) {
        Date expiration = parseToken(jwtToken).getExpiration();
        long diffMillis = expiration.getTime() - System.currentTimeMillis();
        return TimeUnit.MILLISECONDS.toSeconds(Math.max(diffMillis, 0));
    }


    public String refreshToken(String jwtToken){
        Claims claims = parseToken(jwtToken);
        if (isTokenExpired(jwtToken)) {
            claims.remove("tokenType");
            claims.remove("exp");
            return generateToken(claims, claims.getSubject(), TimeUnit.MINUTES.toMillis(24));
        }
        return jwtToken;
    }

    public Object getClaim(String jwtToken, String claimKey) {
        return parseToken(jwtToken).get(claimKey);

    }

    public Map<String, Object> getAllTokenDetails(String jwtToken) {
        if (jwtToken == null || jwtToken.trim().isEmpty()) {
            throw new RuntimeException("Invalid Authorization key: Token is null or empty.");
        }

        try {
            jwtToken = jwtToken.trim();
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith((SecretKey) getSigningKey())
                    .build()
                    .parseSignedClaims(jwtToken);

            Claims claims = jws.getPayload();
            JwsHeader header = jws.getHeader();

            Map<String, Object> tokenDetails = new LinkedHashMap<>();

            // Header details
            tokenDetails.put("token", jwtToken);
            tokenDetails.put("algorithm", header.getAlgorithm());
            tokenDetails.put("type", header.getType());
            tokenDetails.put("kid", header.getKeyId());

            // Payload (claims)
            tokenDetails.put("subject", claims.getSubject());
            tokenDetails.put("issuer", claims.getIssuer());
            tokenDetails.put("audience", claims.getAudience());
            tokenDetails.put("id", claims.getId());
            tokenDetails.put("issuedAt", claims.getIssuedAt());
            tokenDetails.put("expiration", claims.getExpiration());
            tokenDetails.put("notBefore", claims.getNotBefore());
            tokenDetails.put("claims", new HashMap<>(claims));

            // Token status
            boolean isExpired = claims.getExpiration() != null && claims.getExpiration().before(new Date());
            tokenDetails.put("isExpired", isExpired);
            tokenDetails.put("valid", !isExpired);

            // Signature
            String[] parts = jwtToken.split("\\.");
            if (parts.length == 3) {
                tokenDetails.put("signature", parts[2]);
            }

            return tokenDetails;

        } catch (ExpiredJwtException e) {
            throw new RuntimeException("Expired Authorization key: JWT token has expired.", e);
        } catch (MalformedJwtException e) {
            throw new RuntimeException("Malformed Authorization key: Invalid JWT token.", e);
        } catch (UnsupportedJwtException e) {
            throw new RuntimeException("Unsupported Authorization key: JWT token type is unsupported.", e);
        } catch (SecurityException e) {
            throw new RuntimeException("Invalid Authorization key: Signature validation failed.", e);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Malformed Authorization key: JWT claims string is empty.", e);
        } catch (Exception e) {
            throw new RuntimeException("Authorization key validation failed due to an unexpected error.", e);
        }
    }

    public boolean isTokenValidForUser(String token, UserDetails userDetails) {

        if (token == null || token.isBlank() || userDetails == null) {
            return false;
        }

        String usernameFromToken = getUsernameFromToken(token);
        if (usernameFromToken == null || usernameFromToken.isBlank()) {
            return false;
        }

        // 1️⃣ Username must match
        if (!usernameFromToken.equalsIgnoreCase(userDetails.getUsername())) {
            return false;
        }

        // 2️⃣ Token expiration check
        if (isTokenExpired(token)) {
            return false;
        }

        // 3️⃣ Optional: Token issued before password change → invalidate
        if (userDetails instanceof CustomUserDetails customUser) {

            Date issuedAt = getIssuedAtDate(token);
            Date passwordChangedAt = customUser.getEndUser()
                    .getPassword()
                    .getPasswordChangedAt();

            if (issuedAt != null && passwordChangedAt != null &&
                    issuedAt.before(passwordChangedAt)) {
                return false;
            }
        }

        return true;
    }



//    public static void main(String[] args) throws Exception {
//
//        // Create an instance of JWTUtil
//        AuthUtil jwtUtil = new AuthUtil();
//
//        jwtUtil.init();
//        // Sample user details and claims
//        String subject = "testUser";
//        Map<String, Object> claims = new HashMap<>();
//        claims.put("roles", List.of("USER", "ADMIN"));
//
//        // Generate a token
//        String token = jwtUtil.generateToken(claims, subject);
//
//        System.out.println("Generated Token: " + token);
//
//        // Validate the generated token
//        System.out.println("Validate Token: " + jwtUtil.isTokenvalid(token));
//
//        // Get username from the token
//        System.out.println("Username from Token: " + jwtUtil.getUsernameFromToken(token));
//
//        // Get claims
//        System.out.println("Claims: " + jwtUtil.getClaims(token));
//
//        // Check if the token is expired
//        System.out.println("Is Token Expired? " + jwtUtil.isTokenExpired(token));
//
//        // Get specific claim (e.g., roles)
//        System.out.println("Roles from Token: " + jwtUtil.getClaim(token, "roles"));
//
//        // Refresh the token
//        String refreshedToken = jwtUtil.refreshToken(token);
//        System.out.println("Refreshed Token: " + refreshedToken);
//
//        // Validate the refreshed token
//        System.out.println("Validate Refreshed Token: " + jwtUtil.isTokenvalid(refreshedToken));
//
//        // Get token expiration date
//        System.out.println("JWT Token Expiry: " + jwtUtil.getTokenExpiry(refreshedToken));
//
//        // Get all token details
//        Map<String, Object> tokenDetails = jwtUtil.getAllTokenDetails(refreshedToken);
//        System.out.println("Token Details: " + tokenDetails);
//    }
}