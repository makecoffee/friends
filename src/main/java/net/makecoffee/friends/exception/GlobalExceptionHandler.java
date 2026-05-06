package net.makecoffee.friends.exception;

import lombok.extern.slf4j.Slf4j;
import net.makecoffee.friends.friendship.exception.FriendshipException;
import net.makecoffee.friends.user.exception.UserNotFoundException;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public final class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public @NotNull ResponseEntity<String> handle(@NotNull UserNotFoundException exception) {
        log.warn("User with id {} not found.", exception.id());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }

    @ExceptionHandler(FriendshipException.class)
    public @NotNull ResponseEntity<String> handle(@NotNull FriendshipException exception) {
        log.warn("Something went wrong due friendship manipulations: {}.", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(exception.getMessage());
    }
}
