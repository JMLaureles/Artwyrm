package com.example.finalprojectoop.model;

public class UserProfile {
    private String headline;
    private byte[] profilePic; // Store as byte array or InputStream
    private byte[] bannerPic;

    public String getHeadline() {
        return headline;
    }
    public byte[] getProfilePic() {
        return profilePic;
    }
    public byte[] getBannerPic() {
        return bannerPic;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }
    public void setProfilePic(byte[] profilePic) {
        this.profilePic = profilePic;
    }
    public void setBannerPic(byte[] bannerPic) {
        this.bannerPic = bannerPic;
    }

    // Getters and Setters
}
