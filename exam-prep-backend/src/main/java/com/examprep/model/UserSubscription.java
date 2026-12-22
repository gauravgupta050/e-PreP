package com.examprep.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "user_subscriptions")
public class UserSubscription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User user;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "course_id", nullable = false) private Course course;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private SubscriptionStatus status = SubscriptionStatus.PENDING;
    @Column(name = "order_reference", nullable = false, unique = true, length = 100) private String orderReference;
    @Column(name = "payment_reference", length = 120) private String paymentReference;
    @Column(name = "amount_paise", nullable = false) private int amountPaise;
    @Column(nullable = false, length = 3) private String currency = "INR";
    @Column(name = "start_date") private Instant startDate;
    @Column(name = "end_date") private Instant endDate;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User u) { this.user = u; }
    public Course getCourse() { return course; }
    public void setCourse(Course c) { this.course = c; }
    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus s) { this.status = s; }
    public String getOrderReference() { return orderReference; }
    public void setOrderReference(String o) { this.orderReference = o; }
    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String p) { this.paymentReference = p; }
    public int getAmountPaise() { return amountPaise; }
    public void setAmountPaise(int a) { this.amountPaise = a; }
    public String getCurrency() { return currency; }
    public void setCurrency(String c) { this.currency = c; }
    public Instant getStartDate() { return startDate; }
    public void setStartDate(Instant s) { this.startDate = s; }
    public Instant getEndDate() { return endDate; }
    public void setEndDate(Instant e) { this.endDate = e; }
}
