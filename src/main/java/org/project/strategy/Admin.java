package org.project.strategy;

public class Admin implements AccessStrategy{
    @Override
    public boolean canAdd() {
        return true;
    }

    @Override
    public boolean canView() {
        return true;
    }

    @Override
    public boolean canDelete() {
        return true;
    }

    @Override
    public boolean canSecure() {
        return true;
    }


}
