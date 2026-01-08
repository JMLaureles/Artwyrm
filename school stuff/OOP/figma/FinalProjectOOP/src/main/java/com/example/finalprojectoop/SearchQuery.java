package com.example.finalprojectoop;

public class SearchQuery {
    private static SearchQuery instance;

    private String search;

    private SearchQuery() {}

    public static SearchQuery getInstance() {
        if (instance == null) instance = new SearchQuery();
        return instance;
    }

    public String getSearchQuery() {
        return search;
    }

    public void setSearchQuery(String search) {
        this.search = search;
    }
}
