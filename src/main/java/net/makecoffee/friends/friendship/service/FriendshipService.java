package net.makecoffee.friends.friendship.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.makecoffee.friends.friendship.Friendship;
import net.makecoffee.friends.friendship.exception.FriendshipException;
import net.makecoffee.friends.friendship.repository.FriendshipRepository;
import net.makecoffee.friends.user.exception.UserNotFoundException;
import net.makecoffee.friends.user.service.UserService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class FriendshipService {

    UserService service;
    FriendshipRepository repository;

    public Friendship sendRequest(@NotNull Long from, Long to) {
        validateUsersExist(from, to);

        if (from.equals(to)) {
            throw new FriendshipException("Cannot add yourself");
        }

        long low = Math.min(from, to);
        long high = Math.max(from, to);
        return repository.upsertRequest(low, high, from);
    }

    public Page<Long> getFriends(Long userId, Pageable pageable) {
        validateUsersExist(userId);
        return repository.findAcceptedFriends(userId, pageable)
                .map(f -> f.userLowId().equals(userId)
                        ? f.userHighId()
                        : f.userLowId()
                );
    }

    public Page<Friendship> getIncomingRequests(Long userId, Pageable pageable) {
        validateUsersExist(userId);
        return repository.findIncomingRequests(userId, pageable);
    }

    public void cleanupOldPending(Duration ttl) {
        repository.deleteOldPending(LocalDateTime.now().minus(ttl));
    }

    private void validateUsersExist(Long @NotNull ... ids) {
        for (Long id : ids) {
            if (!service.existsById(id)) {
                throw new UserNotFoundException(id);
            }
        }
    }
}