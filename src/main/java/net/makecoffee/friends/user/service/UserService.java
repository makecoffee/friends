package net.makecoffee.friends.user.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.makecoffee.friends.user.data.ViewableUser;
import net.makecoffee.friends.user.exception.UserNotFoundException;
import net.makecoffee.friends.user.mapper.UserMapper;
import net.makecoffee.friends.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class UserService {

    UserRepository repository;

    public Page<ViewableUser> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(UserMapper::toViewable);
    }

    public ViewableUser findById(Long id) {
        return UserMapper.toViewable(repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id))
        );
    }

    public boolean existsById(Long id) {
        return repository.existsById(id);
    }
}
