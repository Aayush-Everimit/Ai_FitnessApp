package com.fitness.activityservice.service;

import com.fitness.activityservice.DTO.ActivityRequest;
import com.fitness.activityservice.DTO.ActivityResponse;
import com.fitness.activityservice.model.Activity;
import com.fitness.activityservice.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final UserValidateService userValidateService;
    private final RabbitTemplate rabbitTemplate;
    @Value("${rabbitmq.exchange.name}")
    private String exchange;
    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    public ActivityResponse trackActivity(ActivityRequest request) {
        boolean isValidUser = userValidateService.validateUser(request.getUserId());
        if (!isValidUser) {
            throw new RuntimeException("Invalid user" + request.getUserId());
        } else {
            Activity activity = Activity.builder()
                    .userId(request.getUserId())
                    .type(request.getActivityType())
                    .duration(request.getDuration())
                    .caloriesBurned(request.getCaloriesBurned())
                    .startTime(request.getStartTime())
                    .additionalMatrics(request.getAdditionalMatrics())
                    .build();
                    Activity savedActivity = activityRepository.save(activity);
                    Activity finalActivity = activityRepository.findById(savedActivity.getId())
                    .orElseThrow(() -> new RuntimeException("Failed to retrieve saved activity for mapping."));

                    try{
                        rabbitTemplate.convertAndSend(exchange, routingKey, savedActivity);
                    }
                    catch (Exception e){
                        log.error("Failed to send saved activity to RabbitMQ.", e);
                    }

            return mapToResponse(finalActivity);
        }
    }

    private ActivityResponse mapToResponse(Activity activity) {
        ActivityResponse activityResponse = new ActivityResponse();
        activityResponse.setId(activity.getId());
        activityResponse.setActivityId(activity.getId());
        activityResponse.setUserId(activity.getUserId());
        activityResponse.setType(activity.getType());
        activityResponse.setDuration(activity.getDuration());
        activityResponse.setCaloriesBurned(activity.getCaloriesBurned());
        activityResponse.setStartTime(activity.getStartTime());
        activityResponse.setAdditionalMatrics(activity.getAdditionalMatrics());
        System.out.println(activity.getUpdatedAt());
        System.out.println(activity.getCreatedAt());
        activityResponse.setCreatedAt(activity.getCreatedAt());
        activityResponse.setUpdatedAt(activity.getUpdatedAt());

        return activityResponse;
    }

    public @Nullable List<ActivityResponse> getUserActivities(String userId)
    {
        List<Activity> activities = activityRepository.findByUserId(userId);
        return activities.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public @Nullable ActivityResponse getActivityById(String activityId) {
        return activityRepository.findById(activityId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Activity not found"));
    }
}