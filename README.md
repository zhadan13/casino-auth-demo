# Game Provider - Casino Platform Authentication Integration POC

B2B2C authentication POC system for Gaming Platforms and Game Providers with JWT-based security and platform-specific
authorization.

## Architecture

### Components

- **JWT Service**: Platform-specific token generation and validation
- **Auth Service**: Game access permissions per platform
- **Game Controller**: Secured game access endpoints
- **Security Filter**: JWT authentication with Spring Security

### Authentication Flow

1. Player authenticates with Gaming Platform
2. Platform generates JWT token with platform-specific secret
3. Player accesses game with JWT Bearer token in Authorization header
4. Game Provider validates token and checks platform permissions for game access

## API Endpoints

### Game Access

```http
POST /auth-demo/games/{game-id} HTTP/1.1
Host: localhost:8080
Authorization: Bearer {jwt-token}
```

### Token Generation (Testing)

```http
POST /auth-demo/test/token?playerId={player-id}&platformId={platform-id} HTTP/1.1
Host: localhost:8080
```

## Use Cases

1. **Authenticated Player Login**: Valid JWT + allowed game → 200 OK
2. **Non-authenticated Access**: Missing/invalid token → 401 Unauthorized
3. **Game Not Allowed**: Valid token but restricted game → 403 Forbidden

## Configuration

#### For POC the hardcoded properties with integration secrets and configuration per Platform have been used

#### For production ready application properties should be moved to Vault secret map or accessed via DB

### Platform Integration Secrets

```properties
secret.platform1=${JWT_SECRET_PLATFORM_1:secret1}
secret.platform2=${JWT_SECRET_PLATFORM2:secret2}
jwt.expiration=${JWT_EXPIRATION:3600000}
```

### Platform Game Permissions

```properties
game.access.platform1=${PLATFORM_1_GAMES:game1,game2,...}
game.access.platform2=${PLATFORM_2_GAMES:game1,game2,...}
```

## Security Features

- **Platform Isolation**: Separate JWT secrets per Platform
- **Stateless Authentication**: No server-side sessions
- **Declarative Authorization**: Declarative permission based authorization per method
- **Token Generation**: Configurable JWT generation (Testing)

## Running

### Application

Start application manually or via CLI:

```bash
mvn spring-boot:run
```

Ensure that application started with local profile and uses local test data.

### Tests

```bash
mvn clean test
```

### Example Usage

#### Postman Collection

**Import Collection:**

1. Download [Auth Demo Project.postman_collection.json](postman/Auth%20Demo%20Project.postman_collection.json)
2. Import into Postman
3. Import environment variables
   from [Auth Demo.postman_environment.json](postman/Auth%20Demo.postman_environment.json)
4. Send provided Generate Test Token request to receive token for service auth
5. Token will be automatically injected into env variable `token` and will be used for API requests as Authorization
6. Set `SERVICE-PATH` Postman env variable to `localhost:8080/auth-demo`
7. Test endpoint access via Postman with and without auth
