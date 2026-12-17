package org.project.strategy;

public class Viewer implements AccessStrategy{

    @Override
    public boolean canAdd() {
        return false;
    }

    @Override
    public boolean canView() {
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
