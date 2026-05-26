package net.makecoffee.friends;

import net.makecoffee.friends.friendship.Friendship;
import net.makecoffee.friends.friendship.FriendshipStatus;
import net.makecoffee.friends.friendship.repository.FriendshipRepository;
import net.makecoffee.friends.friendship.service.FriendshipService;
import net.makecoffee.friends.user.exception.UserNotFoundException;
import net.makecoffee.friends.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FriendshipServiceTest {

    @Mock
    FriendshipRepository repository;

    @Mock
    UserService userService;

    @InjectMocks
    FriendshipService service;

    @Test
    void sendRequest_success() {
        when(userService.existsById(1L)).thenReturn(true);
        when(userService.existsById(2L)).thenReturn(true);
        when(repository.upsertRequest(1L, 2L, 1L)).thenReturn(new Friendship());

        assertNotNull(service.sendRequest(1L, 2L));
        verify(repository).upsertRequest(1L, 2L, 1L);
    }

    @Test
    void sendRequest_userNotFound() {
        when(userService.existsById(1L)).thenReturn(true);
        when(userService.existsById(2L)).thenReturn(false);

        assertThrows(UserNotFoundException.class,
                () -> service.sendRequest(1L, 2L));
    }

    @Test
    void getFriends_success() {
        when(userService.existsById(1L)).thenReturn(true);
        when(repository.findAcceptedFriends(eq(1L), any()))
                .thenReturn(new PageImpl<>(List.of(new Friendship()
                        .userLowId(1L)
                        .userHighId(2L)
                        .status(FriendshipStatus.ACCEPTED))));

        Page<Long> result = service.getFriends(1L, PageRequest.of(0, 10));
        assertEquals(1, result.getTotalElements());
        assertEquals(2L, result.getContent().getFirst());
    }

    @Test
    void cleanup_callsRepository() {
        service.cleanupOldPending(Duration.ofSeconds(20));
        verify(repository).deleteOldPending(any());
    }
}