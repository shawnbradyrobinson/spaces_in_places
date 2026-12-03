package com.project1_sd_2.user.photos;


import com.project1_sd_2.user.User;
import com.project1_sd_2.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PhotoService {

    @Autowired
    PhotoRepository photoRepository;

    @Autowired
    UserRepository userRepository;


    // Create/Store New Photo
    @Transactional
    public void newPhoto(Photo photo) {
        if (photo == null) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Store New Photo. Photo Object missing (was null). "); }
        if ( (photo.getPhotoData() == null) || (photo.getPhotoData().length == 0) ) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Store New Photo. Input photo data missing (was null). "); }

        User user = photo.getUser();

        if (user == null) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Store New Photo. Input User missing from Photo Object (User was null). "); }
        if (user.getId() <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Store New Photo. Input User ID missing (was negative or zero). "); }
        user = userRepository.findById(user.getId());   // Grab entire (and correct) User Object

        photo.setId(0); // Make 'null' - make Hibernate treat this object as a new object. Force to generate a new ID, even if an existing ID is passed in.
        photo.setUser(user);
        photoRepository.save(photo);
    }


    // Get Photo by its ID
    public Photo getPhoto(Integer photoId) {
        if ( (photoId == null) || (photoId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Photo. Photo ID missing (was null, negative, or 0). " );
        }
        return photoRepository.findById((int)photoId);
    }


    // Get a list of Photos by their User ID
    public List<Photo> getPhotos(Integer userId) {
        if (userId == null) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to get List of Photos by User ID. User ID missing (was null). "); }
        return photoRepository.findByUser_id(userId);
    }


    // Get all Photos from the Database
    public List<Photo> getAllPhotos() { return photoRepository.findAll(); }


    // Delete a Photo by its ID
    @Transactional
    public void deletePhoto(int photoId) {
        if (photoId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get Photo. Photo ID missing (was null, negative, or 0). " );
        }
        photoRepository.findById(photoId); // Has checks inside of it.
        photoRepository.deleteById(photoId);
    }


    // Delete a list of Photos by their User ID
    @Transactional
    public void deletePhotos(Integer userId) {
        if (userId == null) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to get List of Photos by User ID. User ID missing (was null). "); }
        List<Photo> photos = photoRepository.findByUser_id(userId);

        for (Photo photo : photos) {    // Check all photos and delete them.
            photoRepository.findById(photo.getId()); // Has checks inside of it. Throws exception if any fail
        }
        photoRepository.deleteByUser_id(userId);
    }

}
