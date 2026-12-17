package org.project.model;

import org.project.strategy.AccessStrategy;

public class User {
    private int id;
    private String name;
    private AccessStrategy accessStrategy;

    public User(int id , String name , AccessStrategy accessStrategy){
        this.id=id;
        this.name=name;
        this.accessStrategy=accessStrategy;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean canAdd(){
        return accessStrategy.canAdd();
    }

    public boolean canView(){
        return accessStrategy.canView();
    }

    public boolean canDelete(){
        return accessStrategy.canDelete();
    }
    public boolean canSecure() {
        return accessStrategy.canSecure();
    }

}
