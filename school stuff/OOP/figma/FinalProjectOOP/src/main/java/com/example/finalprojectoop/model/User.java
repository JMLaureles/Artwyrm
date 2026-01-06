package com.example.finalprojectoop.model;

import java.util.List;

public class User {
    // Base data
    private int userId;

    // Aggregated parts (the other models)
    private UserProfile profile;    // headline, pfp, banner
    private String aboutText;       // from AboutDAO to be fixed
    private List<UserLink> links;   // from LinkDAO
    private List<GalleryImage> gallery; // from GalleryDAO
    private List<PricingTier> pricing; // from PricingDAO

    // Constructor, Getters and Setters
    public void setUserId(int userId) {
        this.userId = userId;
    }
    public void setProfile(UserProfile profile) {
        this.profile = profile;
    }
    public void setAboutText(String aboutText) {
        this.aboutText = aboutText;
    }
    public void setLinks(List<UserLink> links) {
        this.links = links;
    }
    public void setGallery(List<GalleryImage> gallery) {
        this.gallery = gallery;
    }
    public void setPricing(List<PricingTier> pricing) {
        this.pricing = pricing;
    }



}
