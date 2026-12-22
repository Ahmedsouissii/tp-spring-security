# TP Spring Security

Projet unique regroupant les 9 TP de la formation Spring Security (sécurisation d'une API REST).
L'API de base gère des villes et des départements, puis chaque TP ajoute une brique de sécurité.

## Prérequis

- JDK 17
- Maven 3.9+

## Lancement

```bash
mvn spring-boot:run
```

L'API démarre sur `http://localhost:8080`. La base utilisée est H2 en mémoire (recréée à chaque démarrage).

## Comptes créés au démarrage

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| gdupont | user1234 | ROLE_USER |
| aduval | admin1234 | ROLE_ADMIN |

Les mots de passe sont hashés avec BCrypt avant insertion en base.

## Endpoints

| Méthode | URL | Accès |
|---|---|---|
| POST | /login | public (body JSON `{"username": "...", "password": "..."}`) → renvoie le JWT |
| GET | /villes, /villes/{id} | ROLE_USER ou ROLE_ADMIN |
| POST / PUT / DELETE | /villes, /villes/{id} | ROLE_ADMIN |
| GET | /departements, /departements/{code} | ROLE_USER ou ROLE_ADMIN |
| POST / PUT / DELETE | /departements, /departements/{code} | ROLE_ADMIN |

## Correspondance TP → code

- **TP01 – Chaîne de sécurité** : dépendance `spring-boot-starter-security` dans `pom.xml`, première configuration HTTP Basic dans `config/SecurityConfig.java` (au départ GET `/villes` en `permitAll`, le reste authentifié ; remplacé par la suite).
- **TP02 – UserDetailsService en mémoire** : `PasswordEncoder` (BCrypt) dans `SecurityConfig`, classes `model/Role.java` (GrantedAuthority) et `model/Utilisateur.java` (UserDetails), version mémoire dans `tp02/MemoireService.java` (conservée sans `@Service`, remplacée au TP03).
- **TP03 – UserDetailsService en base** : `Role` et `Utilisateur` deviennent des entités JPA, `repository/UtilisateurRepository.java` (`findByUsername`), `security/JpaUserDetailsService.java`, insertion des 2 utilisateurs avec mot de passe BCrypt dans `config/DataInitializer.java`.
- **TP04 – Traçabilité** : colonnes `user_maj` / `date_maj` sur `Ville` et `Departement`, renseignées dans `service/VilleService.java` et `service/DepartementService.java` via `security/SecurityUtils.java`, logs SLF4J vers fichier dans `src/main/resources/logback-spring.xml` (fichier `logs/application.log`).
- **TP05 – Cookie de session** : à l'étape HTTP Basic, une session HTTP avec `JSESSIONID` était créée. Voir dans le navigateur : F12 → Application → Cookies. Ce comportement est désactivé au TP09 (API stateless).
- **TP06 – Sécurité méthode** : `@EnableMethodSecurity(securedEnabled = true)` dans `SecurityConfig`, annotations `@Secured` sur `web/VilleController.java` et `web/DepartementController.java` (GET = USER/ADMIN, POST/PUT/DELETE = ADMIN).
- **TP07 – CSP** : header `Content-Security-Policy` déclaré dans `SecurityConfig` (`http.headers(...)`).
- **TP08 – CORS** : `CorsConfigurationSource` + `http.cors()` dans `SecurityConfig`, `OPTIONS /**` en `permitAll`. Le front de test est dans `tp08-front/index.html` (servi sur `http://localhost:4200` avec `npx http-server -p 4200`). Le `permitAll()` temporaire sur `/villes` utilisé pour le test a été retiré.
- **TP09 – JWT** : dépendances jjwt 0.12.6 dans `pom.xml`, `dto/LoginRequest.java`, `security/JwtUtil.java`, `web/LoginController.java`, `security/JwtAuthenticationFilter.java`, sessions `STATELESS` et filtre ajouté dans `SecurityConfig`. HTTP Basic est remplacé par le Bearer token.

## Tests rapides (HTTPie)

```bash
# TP09 : récupérer un token ADMIN
http POST :8080/login username=aduval password=admin1234

# Appeler une route protégée avec le token
http :8080/villes "Authorization: Bearer <TOKEN_ADMIN>"

# Vérifier qu'un USER ne peut pas créer une ville (403)
http POST :8080/login username=gdupont password=user1234
http POST :8080/villes "Authorization: Bearer <TOKEN_USER>" nom="Lyon" codeDepartement="75"

# Vérifier qu'un ADMIN peut créer une ville (201/200)
http POST :8080/villes "Authorization: Bearer <TOKEN_ADMIN>" nom="Lyon" codeDepartement="75"

# Sans token : 401
http :8080/villes
```

Avec curl :

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"aduval","password":"admin1234"}')

curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/villes
```

## Notes

- TP05 : il faut relancer avec un navigateur pour observer le cookie ; le projet final étant en JWT stateless, ce comportement n'est plus actif.
- TP07 : la CSP ne se voit pas sur l'API seule, on peut vérifier le header dans la réponse (`Content-Security-Policy`).
- TP08 : pour refaire le test CORS, lancer `npx http-server -p 4200` dans `tp08-front`, puis ouvrir `http://localhost:4200`. La page envoie un faux token `Bearer FAKE_TOKEN` : pour que le bouton affiche les villes, remettre temporairement `/villes` en `permitAll()` dans `SecurityConfig` comme demandé dans l'énoncé, puis retirer cette autorisation.
