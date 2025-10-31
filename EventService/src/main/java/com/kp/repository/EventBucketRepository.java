package com.kp.repository;


import com.kp.entities.EventBucket;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventBucketRepository extends JpaRepository<EventBucket, Long> {
    List<EventBucket> findByEventId(Long eventId);
    Optional<EventBucket> findByEventIdAndBucketIndex(Long eventId, int bucketIndex);

    @Modifying
    @Transactional
    @Query("UPDATE EventBucket b SET b.seatsLeft = b.seatsLeft - :qty WHERE b.event.id = :eventId AND b.bucketIndex = :bucketIndex AND b.seatsLeft >= :qty")
    int decrementBucketIfAvailable(@Param("eventId") Long eventId, @Param("bucketIndex") int bucketIndex, @Param("qty") int qty);

    @Modifying
    @Transactional
    @Query("UPDATE EventBucket b SET b.seatsLeft = b.seatsLeft + :qty WHERE b.event.id = :eventId AND b.bucketIndex = :bucketIndex")
    int incrementBucket(@Param("eventId") Long eventId, @Param("bucketIndex") int bucketIndex, @Param("qty") int qty);
}

