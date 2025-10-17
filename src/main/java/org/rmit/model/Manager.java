package org.rmit.model;

import java.io.Serializable;

public class Manager extends Staff implements Serializable {
    private static final long serialVersionUID = 1L;
    public Manager(String staffId, String name, String username, String password) {
        super(staffId, name, username, password);
    }

    @Override
    public String getRole() {
        return "Manager";
    }
}