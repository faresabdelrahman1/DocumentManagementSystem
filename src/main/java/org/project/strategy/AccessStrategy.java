package org.project.strategy;

public interface AccessStrategy {
     boolean canAdd();
     boolean canView();
     boolean canDelete();
     boolean canSecure();
}
