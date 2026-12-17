package org.project.factory;

import org.project.model.User;
import org.project.model.UserRole;
import org.project.strategy.AccessStrategy;
import org.project.strategy.Admin;
import org.project.strategy.Editor;
import org.project.strategy.Viewer;

public class UserFactory {
    public static User createUser(int id , String name, UserRole userRole){

        AccessStrategy strategy;
        switch (userRole){
            case ADMIN -> strategy=new Admin();
            case EDITOR -> strategy=new Editor();
            case VIEWER -> strategy=new Viewer();

            default -> throw new IllegalArgumentException("Invalid user role");
        }
        return new User(id,name,strategy);
    }


}
