package com.examprep.service;

import com.examprep.config.AppProperties;
import com.examprep.dto.Dtos.*;
import com.examprep.exception.ApiException;
import com.examprep.model.*;
import com.examprep.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class SubscriptionService {
    private final CourseRepository courseRepository;
    private final UserSubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final AppProperties props;

    public SubscriptionService(CourseRepository courseRepository,
                               UserSubscriptionRepository subscriptionRepository,
                               UserRepository userRepository,
                               AppProperties props) {
        this.courseRepository = courseRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.props = props;
    }

    public boolean isSubscribedToCourse(Long userId, Long courseId, String role) {
        if ("ADMIN".equals(role)) return true;
        return !subscriptionRepository
                .findActiveForCourse(userId, courseId, SubscriptionStatus.ACTIVE, Instant.now())
                .isEmpty();
    }

    public List<String> getSubscribedCourseCodes(Long userId, String role) {
        if ("ADMIN".equals(role)) {
            return courseRepository.findByActiveTrueOrderByIdAsc().stream().map(Course::getCode).toList();
        }
        return subscriptionRepository.findAllActiveForUser(userId, SubscriptionStatus.ACTIVE, Instant.now())
                .stream().map(s -> s.getCourse().getCode()).distinct().toList();
    }

    public CourseDto getCourse(String code, Long userId, String role) {
        Course c = courseRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found."));
        return new CourseDto(c.getId(), c.getCode(), c.getName(), c.getDescription(),
                c.getPricePaise(), c.getCurrency(), c.getDurationDays(),
                isSubscribedToCourse(userId, c.getId(), role));
    }

    @Transactional
    public PurchaseResponse purchaseCourse(String courseCode, Long userId) {
        Course c = courseRepository.findByCodeIgnoreCase(courseCode)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found."));
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        UserSubscription sub = new UserSubscription();
        sub.setUser(u);
        sub.setCourse(c);
        sub.setOrderReference("ORD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        sub.setAmountPaise(c.getPricePaise());
        sub.setCurrency(c.getCurrency());

        if (props.getPayment().isAllowDemoPurchase()) {
            Instant now = Instant.now();
            sub.setStatus(SubscriptionStatus.ACTIVE);
            sub.setPaymentReference("DEMO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            sub.setStartDate(now);
            sub.setEndDate(now.plus(c.getDurationDays(), ChronoUnit.DAYS));
        } else {
            sub.setStatus(SubscriptionStatus.PENDING);
        }
        subscriptionRepository.save(sub);
        return new PurchaseResponse(sub.getOrderReference(), c.getCode(), sub.getStatus().name(), sub.getAmountPaise(), sub.getCurrency());
    }
}
