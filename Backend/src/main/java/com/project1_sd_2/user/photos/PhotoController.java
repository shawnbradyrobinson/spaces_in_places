package com.project1_sd_2.user.photos;


import com.project1_sd_2.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PhotoController {

    @Autowired
    PhotoService photoService;


    /**
     *      Post Method for a Photo
     * <br> JSON Body Syntax:
     * <br> {                                   <ul>
     *          "Data": "Byte Array",
     * <br>     "User": { "id": "int" }
     * </ul> }
     * @param photo JSON Photo Object to be input. Requires Photo Data and User Object (only needs userId).
     */
    @Transactional
    @PostMapping(path = "/photos")
    public void newPhoto(@RequestBody Photo photo) {
        photoService.newPhoto(photo);
    }


    /**
     * Get Photo by its ID.
     * @param photoId ID of the Photo to get.
     * @return A Photo.
     */
    @GetMapping(path = "/photos/{photoId}")
    public Photo getPhoto(@PathVariable Integer photoId) {
        return photoService.getPhoto(photoId);
    }


    /**
     * Get a list of Photos by their User ID.
     * @param userId ID of User who owns the photos to be gotten.
     * @return A list of Photos owned by a User.
     */
    @GetMapping(path = "/photos/users/{userId}")
    public List<Photo> getPhotos(@PathVariable Integer userId) {
        return photoService.getPhotos(userId);
    }


    /**
     * Get a list of all Photos in the Database
     * @return All Photos in the Database
     */
    @GetMapping(path = "/photos/all")
    public List<Photo> getAllPhotos() { return photoService.getAllPhotos(); }


    /*
     * Change a Photo owned by a User.
     * Only two columns. Does not make sense to have method to PUT or PATCH.
     * Should be done by frontend:
     *   - Store User/Photo
     *   - Delete Original Photo Object
     *   - Create New Photo Object With Updated State(s)
     */


    /**
     * Delete a Photo by its ID
     * @param photoId ID of the Photo to be deleted.
     */
    @Transactional
    @DeleteMapping(path = "/photos/{photoId}")
    public void deletePhoto(@PathVariable Integer photoId) {
        photoService.deletePhoto(photoId);
    }


    /**
     * Delete a list of Photos by their User ID.
     * @param userId ID of the User who owns the Photos to be shadow-banned.
     */
    @Transactional
    @DeleteMapping(path = "/photos/users/{userId}")
    public void deletePhotos(@PathVariable Integer userId) {
        photoService.deletePhotos(userId);
    }

}
