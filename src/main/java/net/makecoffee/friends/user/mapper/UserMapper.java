package net.makecoffee.friends.user.mapper;

import net.makecoffee.friends.user.data.User;
import net.makecoffee.friends.user.data.ViewableUser;
import org.jetbrains.annotations.NotNull;

public final class UserMapper {

    public static @NotNull ViewableUser toViewable(@NotNull User user) {
        return new ViewableUser(user.id(), user.name());
    }
}
