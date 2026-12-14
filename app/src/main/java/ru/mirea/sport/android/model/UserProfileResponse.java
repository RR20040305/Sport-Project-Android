package ru.mirea.sport.android.model;

import java.util.Set;

public class UserProfileResponse {
    public String id;
    public String email;
    public String fullName;
    public Set<String> roles;
    public boolean passwordChangeRequired;
}