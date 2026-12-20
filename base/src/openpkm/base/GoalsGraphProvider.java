/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 *
 * @author Rok Koren
 */
public interface GoalsGraphProvider  
{        
    Goal getGoal(String goalID);      
    List<Goal> getRootGoals();  
    List<ChildrenGoal> getChildrenGoals(String parentID);
    Goal addRootGoal(String name, String description, Goal.Level level, Goal.Priority priority, Set<String> tags);
    ChildrenGoal addChildrenGoal(Goal goal, String name, String description, Goal.Level level, Goal.Priority priority, VisibilityProvider.Modifier visibility, Set<String> tags);
    boolean setGoal(Goal goal, Boolean achieved);
    void selectGoal(Goal goal);
    void clearSelectedGoal(Goal goal);
    Collection<Goal> getSelectedGoals();
    void clearSelectedGoals();
    boolean isGoal(GoalsProvider provider);     
}
