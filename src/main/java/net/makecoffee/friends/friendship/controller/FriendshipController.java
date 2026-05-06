package net.makecoffee.friends.friendship.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.makecoffee.friends.friendship.Friendship;
import net.makecoffee.friends.friendship.service.FriendshipService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
@RequestMapping("api/friends")
public class FriendshipController {

    FriendshipService service;

    @PostMapping("/request")
    public Friendship sendRequest(@RequestParam Long from, @RequestParam Long to) {
        return service.sendRequest(from, to);
    }

    @GetMapping("/{id}")
    public Page<Long> getFriends(@PathVariable("id") Long userId, @PageableDefault(size = 20) Pageable pageable) {
        return service.getFriends(userId, pageable);
    }

    @GetMapping("/{id}/incoming")
    public Page<Friendship> incoming(@PathVariable("id") Long userId, @PageableDefault(size = 20) Pageable pageable) {
        return service.getIncomingRequests(userId, pageable);
    }
}