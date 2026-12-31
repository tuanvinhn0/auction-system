package com.auction.server.service;

import com.auction.exception.AuthenticationException;
import com.auction.exception.ValidationException;
import com.auction.model.Bidder;
import com.auction.model.Seller;
import com.auction.model.User;
import com.auction.server.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserServiceTest {
  private static final String PASSWORD = "secret1";
  private static final String WRONG_PASSWORD = "wrongpw";
  private static final String EMAIL = "login-test@example.com";
  private static final String ADDRESS = "Ha Noi";

  private static class FakeUserRepository implements UserRepository {
    private final Map<Long, User> store = new HashMap<>();

    @Override
    public Map<Long, User> load() {
      return new HashMap<>(store);
    }

    @Override
    public void save(Collection<User> users) {
      // Simulated save: store in memory without writing to disk
      store.clear();
      if (users != null) {
        for (User user : users) {
          store.put(user.getId(), user);
        }
      }
    }
  }

  private FakeUserRepository fakeRepo;
  private UserService userService;

  @BeforeEach
  void setUp() {
    fakeRepo = new FakeUserRepository();
    userService = new UserServiceImpl(fakeRepo);
  }

  @Test
  void testLoginSuccess() {
    String username = uniqueUsername();

    userService.register(new Bidder(username, PASSWORD, EMAIL, ADDRESS));

    User loggedInUser = userService.login(username.toUpperCase(), PASSWORD);

    assertEquals(username, loggedInUser.getUsername(), "Login must return the registered user");
    assertEquals("BIDDER", loggedInUser.getRole(), "Login must preserve the user's role");
  }

  @Test
  void testLoginThrowsAuthenticationExceptionWhenPasswordWrong() {
    String username = uniqueUsername();

    userService.register(new Bidder(username, PASSWORD, EMAIL, ADDRESS));

    assertThrows(AuthenticationException.class,
        () -> userService.login(username, WRONG_PASSWORD),
        "Login with an incorrect password must throw AuthenticationException");
  }

  private String uniqueUsername() {
    return "user" + Long.toHexString(System.nanoTime());
  }

  @Test
  void testLoginThrowsAuthenticationExceptionWhenUserNotFound() {
    assertThrows(AuthenticationException.class,
        () -> userService.login("ghost-user", PASSWORD));
  }

  @Test
  void testRegisterDuplicateUsernameThrowsException() {
    String username = "duplicateUser";
    userService.register(new Bidder(username, PASSWORD, EMAIL, ADDRESS));

    assertThrows(ValidationException.class,
        () -> userService.register(new Bidder(username, "newpass", "new@example.com", "Hanoi")),
        "Registering a duplicate username must throw ValidationException");
  }
  @Test
  void testRegisterNullUserThrowsException() {
    assertThrows(ValidationException.class, () -> userService.register(null));
  }

  @Test
  void testRegisterEmptyUsernameThrowsException() {
    assertThrows(ValidationException.class,
        () -> userService.register(new Bidder("", PASSWORD, EMAIL, ADDRESS)));
  }

  @Test
  void testRegisterInvalidEmailThrowsException() {
    assertThrows(ValidationException.class,
        () -> userService.register(new Bidder("user", PASSWORD, "invalid", ADDRESS)));
  }

  @Test
  void testRegisterWeakPasswordThrowsException() {
    assertThrows(ValidationException.class,
        () -> userService.register(new Bidder("user2", "12", EMAIL, ADDRESS)));
  }

  @Test
  void testDeleteUserRemovesUsernameIndex() {
    String username = uniqueUsername();
    userService.register(new Bidder(username, PASSWORD, EMAIL, ADDRESS));

    User createdUser = userService.login(username, PASSWORD);
    userService.releaseSession(createdUser.getId());
    userService.deleteUser(createdUser.getId());

    assertThrows(AuthenticationException.class,
        () -> userService.login(username, PASSWORD));
  }

  @Test
  void testUpdateUserHashesPasswordAndRefreshesUsernameIndex() {
    String username = uniqueUsername();
    String newUsername = uniqueUsername();
    String newPassword = "secret2";
    userService.register(new Bidder(username, PASSWORD, EMAIL, ADDRESS));

    User createdUser = userService.login(username, PASSWORD);
    userService.releaseSession(createdUser.getId());
    userService.updateUser(createdUser.getId(), newUsername, newPassword, "new@example.com", "Da Nang");

    assertThrows(AuthenticationException.class,
        () -> userService.login(username, PASSWORD));

    User updatedUser = userService.login(newUsername, newPassword);
    assertEquals(newUsername, updatedUser.getUsername());
  }

  @Test
  void testUpdateSellerSuccess() {
    String username = uniqueUsername();
    String newPassword = "seller2";
    userService.register(new Seller(username, PASSWORD, EMAIL, ADDRESS));

    User createdUser = userService.login(username, PASSWORD);
    userService.releaseSession(createdUser.getId());
    userService.updateUser(createdUser.getId(), username, newPassword, EMAIL, "Ho Chi Minh");

    User updatedUser = userService.login(username, newPassword);
    assertEquals("SELLER", updatedUser.getRole());
  }

  @Test
  void testUpdateUserToExistingUsernameThrowsValidationException() {
    String firstUsername = uniqueUsername();
    String secondUsername = uniqueUsername();

    userService.register(new Bidder(firstUsername, PASSWORD, EMAIL, ADDRESS));
    userService.register(new Seller(secondUsername, PASSWORD, "seller@example.com", ADDRESS));

    User firstUser = userService.login(firstUsername, PASSWORD);
    userService.releaseSession(firstUser.getId());

    assertThrows(ValidationException.class,
        () -> userService.updateUser(firstUser.getId(), secondUsername, "newpass1", "new@example.com", "Da Nang"),
        "Updating to an existing username must be rejected");
  }

  @Test
  void testLoginRejectsSecondConcurrentSessionForSameUser() {
    String username = uniqueUsername();
    userService.register(new Bidder(username, PASSWORD, EMAIL, ADDRESS));

    User firstSessionUser = userService.login(username, PASSWORD);

    assertThrows(AuthenticationException.class,
        () -> userService.login(username, PASSWORD),
        "The same account cannot be logged in concurrently on two sessions");

    userService.releaseSession(firstSessionUser.getId());

    User secondSessionUser = userService.login(username, PASSWORD);
    assertEquals(firstSessionUser.getId(), secondSessionUser.getId());
  }

  @Test
  void testSetBannedPreventsLoginUntilUnbanned() {
    String username = uniqueUsername();
    userService.register(new Bidder(username, PASSWORD, EMAIL, ADDRESS));

    User createdUser = userService.login(username, PASSWORD);
    userService.releaseSession(createdUser.getId());
    userService.setBanned(createdUser.getId(), true);

    assertThrows(AuthenticationException.class,
        () -> userService.login(username, PASSWORD),
        "A banned user must not be able to log in");

    userService.setBanned(createdUser.getId(), false);

    User unbannedUser = userService.login(username, PASSWORD);
    assertEquals(createdUser.getId(), unbannedUser.getId());
  }

  @Test
  void testSetBannedNullUserIdThrowsValidationException() {
    assertThrows(ValidationException.class,
        () -> userService.setBanned(null, true));
  }

  @Test
  void testSetBannedUnknownUserThrowsValidationException() {
    assertThrows(ValidationException.class,
        () -> userService.setBanned(999L, true));
  }

  @Test
  void testConcurrentUpdateUserAndRegisterPreventDuplicateUsername() throws Exception {
    String originalUsername = uniqueUsername();
    String targetUsername = uniqueUsername();
    userService.register(new Bidder(originalUsername, PASSWORD, EMAIL, ADDRESS));

    User existingUser = userService.login(originalUsername, PASSWORD);
    userService.releaseSession(existingUser.getId());

    ExecutorService executor = Executors.newFixedThreadPool(2);
    CountDownLatch readyLatch = new CountDownLatch(2);
    CountDownLatch startLatch = new CountDownLatch(1);
    CountDownLatch doneLatch = new CountDownLatch(2);
    AtomicInteger successCount = new AtomicInteger();
    AtomicInteger conflictCount = new AtomicInteger();

    executor.submit(() -> {
      try {
        readyLatch.countDown();
        startLatch.await();
        userService.updateUser(existingUser.getId(), targetUsername, "newpass1", EMAIL, ADDRESS);
        successCount.incrementAndGet();
      } catch (ValidationException e) {
        conflictCount.incrementAndGet();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      } finally {
        doneLatch.countDown();
      }
    });

    executor.submit(() -> {
      try {
        readyLatch.countDown();
        startLatch.await();
        userService.register(new Bidder(targetUsername, "newpass2", "other@example.com", ADDRESS));
        successCount.incrementAndGet();
      } catch (ValidationException e) {
        conflictCount.incrementAndGet();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      } finally {
        doneLatch.countDown();
      }
    });

    assertTrue(readyLatch.await(5, TimeUnit.SECONDS));
    startLatch.countDown();
    assertTrue(doneLatch.await(5, TimeUnit.SECONDS));
    executor.shutdown();

    assertEquals(1, successCount.get(), "Exactly one operation should claim the target username");
    assertEquals(1, conflictCount.get(), "The competing operation must fail with ValidationException");

    long usersWithTargetName = userService.getAllUsers().stream()
        .filter(u -> targetUsername.equalsIgnoreCase(u.getUsername()))
        .count();
    assertEquals(1L, usersWithTargetName, "Only one account may own the target username");
  }
}

