package com.project.activitybooking.service;

import com.project.activitybooking.entity.Activity;
import com.project.activitybooking.repository.ActivityRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;

    public ActivityService(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    // 创建活动
    public Activity create(Activity activity) {
        return activityRepository.save(activity);
    }

    // 查询所有活动
    public List<Activity> getAllActivities() {
        return activityRepository.findAll();
    }

    // 根据 id 查询
    public Activity getById(Long id) {
        return activityRepository.findById(id).orElse(null);
    }

    // 修改活动
    public Activity update(Activity activity) {
        return activityRepository.save(activity);
    }

    // 删除活动
    public void delete(Long id) {
        activityRepository.deleteById(id);
    }
}
