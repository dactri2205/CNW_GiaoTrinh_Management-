package model.bean;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Represents a user's saved textbook bookmark and personal study note.
 */
public class Bookmark implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private int textbookId;
    private String personalNote;
    private Timestamp savedAt;

    // Optional joined textbook details for display
    private Textbook textbook;

    public Bookmark() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getTextbookId() {
        return textbookId;
    }

    public void setTextbookId(int textbookId) {
        this.textbookId = textbookId;
    }

    public String getPersonalNote() {
        return personalNote;
    }

    public void setPersonalNote(String personalNote) {
        this.personalNote = personalNote;
    }

    public Timestamp getSavedAt() {
        return savedAt;
    }

    public void setSavedAt(Timestamp savedAt) {
        this.savedAt = savedAt;
    }

    public Textbook getTextbook() {
        return textbook;
    }

    public void setTextbook(Textbook textbook) {
        this.textbook = textbook;
    }
}
