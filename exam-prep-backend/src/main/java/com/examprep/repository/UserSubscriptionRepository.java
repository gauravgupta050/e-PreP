package com.examprep.repository;
import com.examprep.model.SubscriptionStatus;
import com.examprep.model.UserSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, Long> {
    Optional<UserSubscription> findByOrderReference(String orderReference);
    @Query("SELECT us FROM UserSubscription us WHERE us.user.id = :userId AND us.course.id = :courseId " +
           "AND us.status = :status AND us.endDate > :now ORDER BY us.endDate DESC")
    List<UserSubscription> findActiveForCourse(@Param("userId") Long userId, @Param("courseId") Long courseId,
                                               @Param("status") SubscriptionStatus status, @Param("now") Instant now);
    @Query("SELECT us FROM UserSubscription us WHERE us.user.id = :userId AND us.status = :status AND us.endDate > :now")
    List<UserSubscription> findAllActiveForUser(@Param("userId") Long userId,
                                                @Param("status") SubscriptionStatus status, @Param("now") Instant now);
}
