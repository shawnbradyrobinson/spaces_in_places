package coms309.people;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Provides the Definition/Structure for the people row
 *
 * @author Vivek Bengre
 */
@Getter // Lombok Shortcut for generating getter methods (Matches variable names set ie firstName -> getFirstName)
@Setter // Similarly for setters as well
@NoArgsConstructor // Default constructor
public class Person {
/**
    private String firstName;

    private String lastName;

    private String address;

    private String telephone;
 **/

    // My variables
    private String pinID;   // Making this a string b/c I don't want to add a hash map for ints
    private String location;
    private String note;
    private String firstName;
    private String lastInitial; // Making this a string b/c I don't want to add a hash map for chars

//    public Person(){
//
//    }

    public Person(String pinID, String location, String note, String firstName, String lastInitial){
        this.pinID = pinID;
        this.location = location;
        this.note = note;
        this.firstName = firstName;
        this.lastInitial = lastInitial;

        //this.firstName = firstName;
        //this.lastName = lastName;
        //this.address = address;
        //this.telephone = telephone;
    }


    /**
     * Getter and Setters below are technically redundant and can be removed.
     * They will be generated from the @Getter and @Setter tags above class
     */

//    public String getFirstName() {
//        return this.firstName;
//    }
    public String getPinID() {
        return this.pinID;
    }

//    public void setFirstName(String firstName) {
//        this.firstName = firstName;
//    }
    public void setPinID(String pinID) {
        this.pinID = pinID;
    }

//    public String getLastName() {
//        return this.lastName;
//    }
    public String getLocation() {
        return this.location;
    }

//    public void setLastName(String lastName) {
//        this.lastName = lastName;
//    }
    public void setLocation(String location) {
        this.location = location;
    }

//    public String getAddress() {
//        return this.address;
//    }
    public String getNote() {
        return this.note;
    }

//    public void setAddress(String address) {
//        this.address = address;
//    }
    public void setNote(String note) {
        this.note = note;
    }

//    public String getTelephone() {
//        return this.telephone;
//    }
    public String getFirstName() {
        return this.firstName;
    }

//    public void setTelephone(String telephone) {
//        this.telephone = telephone;
//    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastInitial() {
        return this.lastInitial;
    }

    public void setLastInitial(String lastInitial) {
        this.lastInitial = lastInitial;
    }

    @Override
    public String toString() {
        return pinID + " "
               + location + " "
               + note + " "
               + firstName + " "
                + lastInitial;
    }
}
