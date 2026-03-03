package com.project.activitybooking.repository;

import com.project.activitybooking.entity.ActivityBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActivityBookingRepository extends JpaRepository<ActivityBooking, Long> {
    Optional<ActivityBooking> findByUserIdAndActivityId(Long userId, Long activityId);
    List<ActivityBooking> findByActivityId(Long activityId);

}
