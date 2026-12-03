package com.project1_sd_2.user.photos;


import org.springframework.boot.actuate.autoconfigure.observation.ObservationProperties;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * @author Isaiah Pridie
 */

public interface PhotoRepository extends JpaRepository<Photo, Integer> {


    // Add checking here for Photo objects
    Photo findPhotoById(int id);
    default Photo findById(int id) {        // "Interface abstract methods cannot have a body" - IntelliJ before adding default
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo ID missing (was negative or 0). "); }

        Photo photo = findPhotoById(id);
        if (photo == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo does not exist for Photo ID (was null). " ); }
        if (photo.getUser() == null ) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Photo User missing (was null). "); }
        if (photo.getUser().getId() <= 0) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Photo User ID missing (was negative or 0). "); }
        if ( (photo.getPhotoData() == null) || (photo.getPhotoData().length == 0) ) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Photo Data missing (was null)" ); }

        return photo;
    }


    List<Photo> findPhotoByUser_id(int id);
    default List<Photo> findByUser_id(int id){
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to get List of Photos by User ID. User ID missing (was negative or 0). "); }
        List<Photo> photos = findPhotoByUser_id(id);

        // Check every photo. If something fails, an exception is thrown
        for (Photo photo : photos) { findById(photo.getId()); }

        return photos;
    }


    Photo findByIdAndUser_id(int photoId, int userId);

    @Transactional
    void deleteById(int id);

    @Transactional
    void deleteByUser_id(int userId);



}
