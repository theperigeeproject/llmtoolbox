package pl.perigee.llmtoolbox.security;

import pl.perigee.llmtoolbox.domain.User;
import pl.perigee.llmtoolbox.domain.ApiKey;
import pl.perigee.llmtoolbox.security.ApiKeyResolver;
import pl.perigee.llmtoolbox.service.ApiKeyService;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class ApiKeyResolverTest {

    @Inject
    ApiKeyResolver apiKeyResolver;

    @Inject
    ApiKeyService apiKeyService;

    @BeforeEach
    @Transactional
    void cleanUp() {
        ApiKey.findAll().stream().forEach(ak -> ak.delete());
        // Clean up test users except admin
        User.findAll().stream()
            .map(u -> (User) u)
            .filter(u -> !"admin".equals(u.username))
            .forEach(u -> u.delete());
    }

    @Test
    void testResolveNullKey() {
        Optional<pl.perigee.llmtoolbox.security.ApiKey> resolved = apiKeyResolver.resolve(null);
        assertFalse(resolved.isPresent());
    }

    @Test
    void testResolveBlankKey() {
        Optional<pl.perigee.llmtoolbox.security.ApiKey> resolved = apiKeyResolver.resolve("   ");
        assertFalse(resolved.isPresent());
    }

    @Test
    void testResolveEmptyKey() {
        Optional<pl.perigee.llmtoolbox.security.ApiKey> resolved = apiKeyResolver.resolve("");
        assertFalse(resolved.isPresent());
    }

    @Test
    @Transactional
    void testResolveUserApiKey() {
        // Create a user first
        User user = User.create("testuser", BcryptUtil.bcryptHash("password"), "user");
        user.persist();

        // Create an API key for the user
        ApiKeyService.CreateResult result = apiKeyService.create(user.id, "Test Key");

        Optional<pl.perigee.llmtoolbox.security.ApiKey> resolved = apiKeyResolver.resolve(result.rawKey);
        assertTrue(resolved.isPresent());
        assertEquals("testuser", resolved.get().username);
        assertEquals("user", resolved.get().role);
        assertFalse(resolved.get().isAdmin());
    }

    @Test
    void testResolveInvalidKey() {
        Optional<pl.perigee.llmtoolbox.security.ApiKey> resolved = apiKeyResolver.resolve("invalid-key");
        assertFalse(resolved.isPresent());
    }

    @Test
    @Transactional
    void testResolveUserKeyWithAdminRole() {
        User admin = User.create("admin2", BcryptUtil.bcryptHash("password"), "admin");
        admin.persist();

        ApiKeyService.CreateResult result = apiKeyService.create(admin.id, "Admin Key");

        Optional<pl.perigee.llmtoolbox.security.ApiKey> resolved = apiKeyResolver.resolve(result.rawKey);
        assertTrue(resolved.isPresent());
        assertTrue(resolved.get().isAdmin());
    }
}
