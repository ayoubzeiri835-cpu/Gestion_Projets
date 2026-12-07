package org.example.gestionProjets.filter;

import org.example.gestionProjets.config.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.gestionProjets.services.UtilisateurService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
//OncePerRequestFilter garantit que ce filtre est exécuté une seule fois par requête HTTP.
@Component//@Component, donc il est géré automatiquement par Spring Boot.
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UtilisateurService utilisateurService;

    public JwtFilter(JwtUtils jwtUtils, UtilisateurService utilisateurService) {
        this.jwtUtils = jwtUtils;
        this.utilisateurService = utilisateurService;
    }
/*Cette méthode est exécutée à chaque requête HTTP.
Elle permet d’intercepter, lire le JWT, le valider, et authentifier l’utilisateur dans le contexte Spring Security.*/
   /* @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        String username = null;
        String jwt = null;
//Vérifie si un token existe dans l'en-tête HTTP Authorization
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            //Extrait le token (sans "Bearer ")
            jwt = authHeader.substring(7);
            //Extrait le username depuis le token grâce à jwtUtils
            username = jwtUtils.extractUsername(jwt);
        }
//Vérifier si l’utilisateur n’est pas encore authentifié  Pour ne pas réauthentifier un utilisateur déjà en session dans SecurityContext.
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Charger les détails utilisateur
            UserDetails userDetails = utilisateurService.loadUserByUsername(username);
            //valider le token vérifie si le token est :
            //Authentique (le subject correspond à l’utilisateur connecté)
            //Non expiré
            if (jwtUtils.validateToken(jwt, userDetails)) {
                //Crée un objet UsernamePasswordAuthenticationToken (= identifie l'utilisateur)
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                //Injecte cette authentification dans le contexte de sécurité Spring (SecurityContextHolder)
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
           //authToken=authentificationToken
            }
        }
        //Très important : passe la main au filtre suivant. Sinon, la requête sera bloquée.
        //Continue le traitement de la requête avec les autres filtres ou composants.
        filterChain.doFilter(request, response);
    }*/
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = null;
        String username = null;

        // 1️⃣ Récupérer le token depuis les cookies
        if (request.getCookies() != null) {
            token = Arrays.stream(request.getCookies())
                    .filter(c -> "jwtToken".equals(c.getName()))
                    .findFirst()
                    .map(Cookie::getValue)
                    .orElse(null);
        }

        // 2️⃣ Extraire le username depuis le token
        if (token != null) {
            try {
                username = jwtUtils.getUsernameFromToken(token);
            } catch (Exception e) {
                // Token invalide → on laisse passer sans authentifier
                filterChain.doFilter(request, response);
                return;
            }
        }

        // 3️⃣ Vérifier que l'utilisateur n'est PAS déjà authentifié
       if (username != null &&
            SecurityContextHolder.getContext().getAuthentication() == null) {

            // Charger l'utilisateur depuis la DB
            UserDetails userDetails = utilisateurService.loadUserByUsername(username);

            // 4️⃣ Valider le token
            if (jwtUtils.validateToken(token, userDetails)) {

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // 5️⃣ Injecter l'authentification dans Spring Security
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        // 6️⃣ Continuer la chaîne de filtres
        filterChain.doFilter(request, response);
    }

}
