
package com.oshistock.backend.model;

import java.time.LocalDate;

public class CD {

    private long id;
    private String title;
    private String artist;
    private LocalDate releaseDate;
    private String version;
    private String jacketImageUrl;

    public CD() {
    }

    public CD(long id, String title, String artist,
              LocalDate releaseDate, String version,
              String jacketImageUrl) {

        this.id = id;
        this.title = title;
        this.artist = artist;
        this.releaseDate = releaseDate;
        this.version = version;
        this.jacketImageUrl = jacketImageUrl;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getJacketImageUrl() {
        return jacketImageUrl;
    }

    public void setJacketImageUrl(String jacketImageUrl) {
        this.jacketImageUrl = jacketImageUrl;
    }
}
