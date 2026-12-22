package com.examprep.controller;

import com.examprep.dto.Dtos.CourseDto;
import com.examprep.dto.Dtos.PurchaseResponse;
import com.examprep.security.UserPrincipal;
import com.examprep.service.SubscriptionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final SubscriptionService subService;

    public CourseController(SubscriptionService subService) {
        this.subService = subService;
    }

    @GetMapping("/{code}")
    public CourseDto getCourse(@PathVariable String code, @AuthenticationPrincipal UserPrincipal user) {
        return subService.getCourse(code, user.getId(), user.getRole());
    }

    @PostMapping("/{code}/purchase")
    public PurchaseResponse purchase(@PathVariable String code, @AuthenticationPrincipal UserPrincipal user) {
        return subService.purchaseCourse(code, user.getId());
    }
}
