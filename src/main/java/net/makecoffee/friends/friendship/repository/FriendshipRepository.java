package net.makecoffee.friends.friendship.repository;

import net.makecoffee.friends.friendship.Friendship;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @Modifying
    @Query(value = """
            INSERT INTO friendships (user_low_id, user_high_id, requester_id, status, created_at, updated_at)
                        VALUES (:low, :high, :requesterId, 'PENDING', now(), now())
                        ON CONFLICT (user_low_id, user_high_id) DO UPDATE
                        SET status = CASE
                                    WHEN friendships.status = 'PENDING'
                                                AND friendships.requester_id != :requesterId
                                    THEN 'ACCEPTED'
                                    ELSE friendships.status
                        END,
                        updated_at = now()
                        RETURNING *
            """, nativeQuery = true)
    Friendship upsertRequest(Long low, Long high, Long requesterId);

    @Query("""
            SELECT f FROM Friendship f
            WHERE f.status = 'ACCEPTED'
            AND (f.userLowId = :userId OR f.userHighId = :userId)
            """)
    Page<Friendship> findAcceptedFriends(Long userId, Pageable pageable);

    @Query("""
            SELECT f FROM Friendship f
            WHERE f.status = 'PENDING'
            AND f.userHighId = :userId
            AND f.requesterId <> :userId
            """)
    Page<Friendship> findIncomingRequests(Long userId, Pageable pageable);

    @Modifying
    @Query("""
            DELETE FROM Friendship f
            WHERE f.status = 'PENDING'
            AND f.createdAt < :threshold
            """)
    void deleteOldPending(LocalDateTime threshold);
}