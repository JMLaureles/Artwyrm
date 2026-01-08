/*package com.example.finalprojectoop.dao;

import com.example.finalprojectoop.model.User;

public class UserService {
    private UserProfileDAO profileDAO = new UserProfileDAO();
    private LinkDAO linkDAO = new LinkDAO();
    private GalleryDAO galleryDAO = new GalleryDAO();
    // ... add other DAOs

    public User getCompleteUser(int userId) {
        User fullUser = new User();
        fullUser.setUserId(userId);

        // Fetch each part from its respective DAO
        fullUser.setProfile(profileDAO.getUserProfile(userId));
        //fullUser.setLinks(linkDAO.getLinksByUserId(userId));
        //fullUser.setGallery(galleryDAO.getImagesByUserId(userId));
        // fullUser.setPricing(pricingDAO.getTiers(userId));

        return fullUser;
    }
}*/