package org.project.strategy;

public class Editor implements AccessStrategy {

    @Override
    public boolean canAdd() {
        return true;
    }

    @Override
    public boolean canView(){
        return true;
    }

    @Override
    public boolean canDelete() {
        return false;
    }

    @Override
    public boolean canSecure() {
        return false;
    }


}
