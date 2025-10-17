package org.rmit.model;

import java.io.Serializable;

public class Nurse extends Staff implements Serializable {
    private static final long serialVersionUID = 1L;
    public Nurse(String staffId, String name, String username, String password) {
        super(staffId, name, username, password);
    }

    @Override
    public String getRole() {
        return "Nurse";
    }
}