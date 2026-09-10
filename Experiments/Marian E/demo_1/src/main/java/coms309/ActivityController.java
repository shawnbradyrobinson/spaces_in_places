package coms309;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class ActivityController {

    private final List<Activity> activities = new ArrayList<>();

    public ActivityController() {
        activities.add(new Activity(1, "Basketball"));
        activities.add(new Activity(2, "Movie Night"));
    }

    // 8. LIST
    @GetMapping("/activities")
    public List<Activity> getActivities() {
        return activities;
    }

    // 5. READ + 3. PATH PARAMETER
    @GetMapping("/activities/{id}")
    public Activity getActivity(@PathVariable int id) {
        for (Activity activity : activities) {
            if (activity.getId() == id) {
                return activity;
            }
        }
        return null;
    }

    // 2. QUERY PARAMETER
    @GetMapping("/activities/search")
    public List<Activity> searchActivities(@RequestParam String name) {
        List<Activity> results = new ArrayList<>();

        for (Activity activity : activities) {
            if (activity.getName().toLowerCase().contains(name.toLowerCase())) {
                results.add(activity);
            }
        }

        return results;
    }

    // 4. CREATE + 1. REQUEST BODY
    @PostMapping("/activities")
    public Activity createActivity(@RequestBody Activity activity) {
        int newId = activities.size() + 1;
        activity.setId(newId);

        if (activity.getPeople() == null) {
            activity.setPeople(new ArrayList<>());
        }

        activities.add(activity);
        return activity;
    }

    // Add a person to an activity.
    // This also demonstrates path and query parameters.
    @PostMapping("/activities/{id}/people")
    public Activity addPerson(@PathVariable int id, @RequestParam String name) {
        Activity activity = getActivity(id);

        if (activity != null) {
            activity.getPeople().add(name);
        }

        return activity;
    }

    // 6. UPDATE + 1. REQUEST BODY + 3. PATH PARAMETER
    @PutMapping("/activities/{id}")
    public Activity updateActivity(@PathVariable int id, @RequestBody Activity updatedActivity) {
        Activity activity = getActivity(id);

        if (activity != null) {
            activity.setName(updatedActivity.getName());

            if (updatedActivity.getPeople() != null) {
                activity.setPeople(updatedActivity.getPeople());
            }
        }

        return activity;
    }

    // 7. DELETE + 3. PATH PARAMETER
    @DeleteMapping("/activities/{id}")
    public String deleteActivity(@PathVariable int id) {
        Activity activity = getActivity(id);

        if (activity != null) {
            activities.remove(activity);
            return "Activity deleted";
        }

        return "Activity not found";
    }
}
