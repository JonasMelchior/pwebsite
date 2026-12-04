package org.jonas.model;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class Wishlist {
    public String title;
    public String description;
    public String date;
    public String contentHtml;

    public Wishlist() {}

    public Wishlist(String title, String description, String date, String contentHtml) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.contentHtml = contentHtml;
    }
}
