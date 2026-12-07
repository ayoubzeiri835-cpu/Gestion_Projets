package org.example.gestionProjets.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JwtUtils {
    
    @Value("${jwt.secret}")
    private String secretKey;
    
    @Value("${jwt.expiration}")
    private Long expirationTime;

    /**
     * Génère un token JWT à partir de l'utilisateur authentifié.
     */
    public String generateToken(UserDetails userDetails) {
        System.out.println("=== DÉBUT GÉNÉRATION TOKEN JWT ===");
        System.out.println("Username: " + userDetails.getUsername());
        System.out.println("Authorities: " + userDetails.getAuthorities());
        
        try {
            // Crée une map de claims
            Map<String, Object> claims = new HashMap<>();
            List<String> authorities = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());
            claims.put("authorities", authorities);
            
            String token = createToken(claims, userDetails.getUsername());
            
            // Vérification du token généré
            System.out.println("✅ Token généré avec succès!");
            System.out.println("Longueur token: " + token.length());
            
            // Vérifier le format JWT (doit avoir 3 parties séparées par des points)
            String[] tokenParts = token.split("\\.");
            System.out.println("Nombre de parties: " + tokenParts.length);
            
            if (tokenParts.length != 3) {
                System.err.println("⚠️ ATTENTION: Token mal formaté! Attendu 3 parties, obtenu: " + tokenParts.length);
                System.err.println("Token: " + token);
            } else {
                System.out.println("Format JWT: ✅ Valide");
                System.out.println("Header: " + tokenParts[0]);
                System.out.println("Payload: " + tokenParts[1]);
                System.out.println("Signature (premiers 10 chars): " + 
                    (tokenParts[2].length() > 10 ? tokenParts[2].substring(0, 10) + "..." : tokenParts[2]));
            }
            
            System.out.println("=== FIN GÉNÉRATION TOKEN JWT ===\n");
            return token;
            
        } catch (Exception e) {
            System.err.println("❌ ERREUR dans generateToken: " + e.getClass().getName());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Échec de génération du token JWT: " + e.getMessage(), e);
        }
    }

    /**
     * Construit et signe un token JWT
     */
    private String createToken(Map<String, Object> claims, String subject) {
        System.out.println("Création token pour: " + subject);
        
        try {
            // Obtenir la clé de signature
            Key signingKey = getSigningKey();
            System.out.println("Clé de signature obtenue: " + (signingKey != null ? "OK" : "NULL"));
            
            // Vérifier l'algorithme
            System.out.println("Algorithm: HS256");
            System.out.println("Expiration: " + expirationTime + "ms (" + (expirationTime/1000/60/60) + " heures)");
            
            // Construire le token
            String token = Jwts.builder()
                    .setClaims(claims)
                    .setSubject(subject)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                    .signWith(signingKey, SignatureAlgorithm.HS256) // Explicitement utiliser HS256
                    .compact();
            
            return token;
            
        } catch (Exception e) {
            System.err.println("❌ ERREUR dans createToken: " + e.getClass().getName());
            System.err.println("Message: " + e.getMessage());
            
            // Vérification spécifique pour la clé
            if (e instanceof SecurityException || e instanceof IllegalArgumentException) {
                System.err.println("Problème probable avec la clé secrète!");
                System.err.println("Vérifiez que jwt.secret dans application.properties est:");
                System.err.println("1. En format Base64 valide");
                System.err.println("2. Au moins 32 caractères Base64");
                System.err.println("3. Sans espaces ou caractères spéciaux");
            }
            
            throw e;
        }
    }

    /**
     * Convertit la clé secrète en objet Key utilisable par JWT.
     */
    private Key getSigningKey() {
        System.out.println("Création de la clé de signature...");
        System.out.println("Secret key (premiers 30 chars): " + 
            (secretKey != null && secretKey.length() > 30 ? secretKey.substring(0, 30) + "..." : secretKey));
        
        try {
            // Vérifier que la clé n'est pas null ou vide
            if (secretKey == null || secretKey.trim().isEmpty()) {
                throw new IllegalArgumentException("La clé secrète JWT est vide dans application.properties!");
            }
            
            // Nettoyer la clé
            secretKey = secretKey.trim();
            System.out.println("Secret key nettoyée, longueur: " + secretKey.length());
            
            // Vérifier le format Base64
            if (!isValidBase64(secretKey)) {
                System.err.println("⚠️ La clé ne semble pas être en Base64 valide!");
                System.err.println("Générez une nouvelle clé avec: openssl rand -base64 32");
                
                // Tentative de récupération: peut-être que c'est déjà du base64 mais avec des retours à la ligne
                String cleanedKey = secretKey.replaceAll("\\s+", "");
                if (isValidBase64(cleanedKey)) {
                    System.out.println("Clé nettoyée (sans espaces) semble valide");
                    secretKey = cleanedKey;
                }
            }
            
            byte[] keyBytes;
            try {
                keyBytes = Decoders.BASE64.decode(secretKey);
                System.out.println("✅ Décodage Base64 réussi!");
                System.out.println("Longueur clé décodée: " + keyBytes.length + " bytes");
                
                // Pour HS256, besoin d'au moins 256 bits (32 bytes)
                if (keyBytes.length < 32) {
                    System.err.println("⚠️ ATTENTION: Clé trop courte pour HS256!");
                    System.err.println("Minimum 32 bytes requis, obtenu: " + keyBytes.length);
                    System.err.println("Utilisez: openssl rand -base64 32");
                    
                    // Padding si nécessaire (solution temporaire)
                    if (keyBytes.length < 32) {
                        byte[] paddedKey = new byte[32];
                        System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 32));
                        keyBytes = paddedKey;
                        System.err.println("Clé padding appliquée à 32 bytes");
                    }
                }
                
            } catch (Exception e) {
                System.err.println("❌ Échec du décodage Base64: " + e.getMessage());
                
                // Solution d'urgence: utiliser la clé comme bytes UTF-8
                System.err.println("Tentative d'utilisation brute UTF-8...");
                keyBytes = secretKey.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                
                // Padding à 32 bytes minimum
                if (keyBytes.length < 32) {
                    byte[] paddedKey = new byte[32];
                    System.arraycopy(keyBytes, 0, paddedKey, 0, keyBytes.length);
                    keyBytes = paddedKey;
                }
                
                System.err.println("Clé brute utilisée: " + keyBytes.length + " bytes");
            }
            
            Key key = Keys.hmacShaKeyFor(keyBytes);
            System.out.println("✅ Clé de signature générée avec succès");
            return key;
            
        } catch (Exception e) {
            System.err.println("❌ ERREUR dans getSigningKey: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Impossible de créer la clé de signature JWT. Vérifiez jwt.secret dans application.properties", e);
        }
    }
    
    /**
     * Vérifie si une chaîne est en Base64 valide
     */
    private boolean isValidBase64(String str) {
        if (str == null) return false;
        
        // Expression régulière pour Base64
        String base64Pattern = "^[A-Za-z0-9+/]+=*$";
        
        // Vérifier la longueur (multiple de 4)
        if (str.length() % 4 != 0) {
            return false;
        }
        
        return str.matches(base64Pattern);
    }

    /**
     * Méthode utilitaire pour générer une nouvelle clé secrète
     */
    public String generateNewSecretKey() {
        byte[] keyBytes = new byte[32]; // 256 bits pour HS256
        new java.security.SecureRandom().nextBytes(keyBytes);
        return Encoders.BASE64.encode(keyBytes);
    }

    /**
     * Vérifie si le token est valide
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            String username = extractUsername(token);
            boolean isValid = username.equals(userDetails.getUsername()) && !isTokenExpired(token);
            System.out.println("Validation token pour " + username + ": " + (isValid ? "✅" : "❌"));
            return isValid;
        } catch (Exception e) {
            System.err.println("Erreur validation token: " + e.getMessage());
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        try {
            return extractExpirationDate(token).before(new Date());
        } catch (Exception e) {
            System.err.println("Erreur vérification expiration: " + e.getMessage());
            return true;
        }
    }

    public String extractUsername(String token) {
        try {
            return extractClaim(token, Claims::getSubject);
        } catch (Exception e) {
            System.err.println("Erreur extraction username: " + e.getMessage());
            throw e;
        }
    }

    private Date extractExpirationDate(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        try {
            final Claims claims = extractAllClaims(token);
            return claimsResolver.apply(claims);
        } catch (Exception e) {
            System.err.println("Erreur extraction claim: " + e.getMessage());
            throw e;
        }
    }

    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            System.err.println("Token expiré: " + e.getMessage());
            throw e;
        } catch (MalformedJwtException e) {
            System.err.println("Token mal formé: " + e.getMessage());
            throw e;
        } catch (SecurityException e) {
            System.err.println("Erreur de signature: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("Erreur parsing token: " + e.getMessage());
            throw e;
        }
    }
    public String getUsernameFromToken(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    public List<String> extractAuthorities(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.get("authorities", List.class);
        } catch (Exception e) {
            System.err.println("Erreur extraction authorities: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}