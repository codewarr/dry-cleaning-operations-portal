package model;

public class Inspection {
    private final String photoLabel;
    private final String note;
    private final String imagePath;

    public Inspection(String photoLabel, String note) {
        this(photoLabel, note, "");
    }

    public Inspection(String photoLabel, String note, String imagePath) {
        this.photoLabel = photoLabel;
        this.note = note;
        this.imagePath = imagePath != null ? imagePath : "";
    }

    public String getPhotoLabel() {
        return photoLabel;
    }

    public String getNote() {
        return note;
    }

    public String getImagePath() {
        return imagePath;
    }
}