package coms309.people;

import org.springframework.web.bind.annotation.*;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

@RestController
public class PeopleController {

    // Note that there is only ONE instance of PeopleController in 
    // Springboot system.
    HashMap<String, Person> peopleList = new  HashMap<>();

    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL

    // THIS IS THE LIST OPERATION
    // gets all the people in the list and returns it in JSON format
    // This controller takes no input. 
    // Springboot automatically converts the list to JSON format 
    // in this case because of @ResponseBody
    // Note: To LIST, we use the GET method
    @GetMapping("/people")
    public  HashMap<String,Person> getAllPersons() {
        return peopleList;
    }


//  {
//      "pinID": "1",
//      "location": "Library",
//      "note": "Updated note",
//      "firstName": "Isaiah",
//      "lastInitial": "P"
//  }

    // THIS IS THE CREATE OPERATION
    // springboot automatically converts JSON input into a person object and 
    // the method below enters it into the list.
    // It returns a string message in THIS example.
    // Note: To CREATE we use POST method
    @PostMapping("/people")
    public  String createPerson(@RequestBody Person person) {
        System.out.println(person);
        peopleList.put(person.getPinID(), person);
        String s = "New Location, "+ person.getPinID() + " at " + person.getLocation() + ". . . Saved";
        return s;
        //public  ResponseEntity<Map<String, String>>  //unused
        // createPerson(@RequestBody Person person) { // unused
        //Map <String, String> body = new HashMap<>();// unused
        //body.put("message", s); // unused
        //ResponseEntity<>(body, HttpStatus.OK); // unused
    }

    // THIS IS THE READ OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We extract the person from the HashMap.
    // springboot automatically converts Person to JSON format when we return it
    // Note: To READ we use GET method
    @GetMapping("/people/{pinID}")
    public Person getPerson(@PathVariable String pinID) {
        Person p = peopleList.get(pinID);
        return p;
    }


    // http://localhost:8080/people/contains?search=<String>
    
    // THIS IS A GET METHOD
    // RequestParam is expected from the request under the key "name"
    // returns all names that contains value passed to the key "name"
    @GetMapping("/people/contains")
    public List<Person> getPersonByParam(@RequestParam("search") String pinID) {    // URL is people/search?=<String>
        List<Person> res = new ArrayList<>(); 
        for (Person p : peopleList.values()) {
            if (p.getPinID().contains(pinID) || p.getLocation().contains(pinID) || p.getFirstName().contains(pinID) || p.getLastInitial().contains(pinID))
                res.add(p);
        }                       // ISAIAH HERE! It does not search note. If Note is null, it will throw an error
        return res;
    }

    // THIS IS THE UPDATE OPERATION
    // We extract the person from the HashMap and modify it.
    // Springboot automatically converts the Person to JSON format
    // Springboot gets the PATHVARIABLE from the URL
    // Here we are returning what we sent to the method
    // Note: To UPDATE we use PUT method
    @PutMapping("/people/{pinID}")
    public Person updatePerson(@PathVariable String pinID, @RequestBody Person p) {
        peopleList.replace(pinID, p);
        return peopleList.get(pinID);
    }


    // THIS IS THE DELETE OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We return the entire list -- converted to JSON
    // Note: To DELETE we use delete method
    
    @DeleteMapping("/people/{pinID}")
    public HashMap<String, Person> deletePerson(@PathVariable String pinID) {
        peopleList.remove(pinID);
        return peopleList;
    }
} // end of people controller

