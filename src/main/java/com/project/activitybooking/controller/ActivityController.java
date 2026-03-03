package com.project.activitybooking.controller;

import com.project.activitybooking.entity.Activity;
import com.project.activitybooking.service.ActivityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    // 创建活动 - POST /activity/create
    @PostMapping("/create")
    public Activity create(@RequestBody Activity activity) {
        return activityService.create(activity);
    }

    // 查询全部活动 - GET /activity/list
    @GetMapping("/list")
    public List<Activity> list() {
        return activityService.getAllActivities();
    }

    // 根据 ID 查询 - GET /activity/{id}
    @GetMapping("/{id}")
    public Activity get(@PathVariable Long id) {
        return activityService.getById(id);
    }

    // 修改活动 - PUT /activity/update
    @PutMapping("/update")
    public Activity update(@RequestBody Activity activity) {
        return activityService.update(activity);
    }

    // 删除活动 - DELETE /activity/{id}
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        activityService.delete(id);
        return "Deleted";
    }
}
