package model.bean;

import java.io.Serializable;

/**
 * Represents a subject/curriculum category.
 */
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String code;
    private String name;
    private String description;

    public Category() {
    }

    public Category(int id, String code, String name, String description) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
