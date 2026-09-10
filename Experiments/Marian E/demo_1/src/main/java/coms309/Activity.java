package coms309;

import java.util.ArrayList;
import java.util.List;

public class Activity {

    private int id;
    private String name;
    private List<String> people;

    public Activity() {
        people = new ArrayList<>();
    }

    public Activity(int id, String name) {
        this.id = id;
        this.name = name;
        this.people = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getPeople() {
        return people;
    }

    public void setPeople(List<String> people) {
        this.people = people;
    }
}
