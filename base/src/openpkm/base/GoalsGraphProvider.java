/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;

/**
 *
 * @author Rok Koren
 */
public interface GoalsGraphProvider  
{
    String PROP_NEO4J_INSTANCE_ID = "neo4j.instance.id";
    
    Goal getGoal(String goalID); 
    SortedSet<Goal> getRootGoalsSorted();    
    List<Goal> getRootGoals(String visibilityID);  
    List<ChildrenGoal> getChildrenGoals(String parentID);
    Goal addRootGoal(String visibilityID, String name, String description, Goal.Level level, Goal.Priority priority, Set<String> tags);
    ChildrenGoal addChildrenGoal(String visibilityID, Goal goal, String name, String description, Goal.Level level, Goal.Priority priority, Set<String> tags);
    boolean setGoal(Goal goal, Boolean achieved);
    void selectGoal(Goal goal);
    void clearSelectedGoal(Goal goal);
    Collection<Goal> getSelectedGoals();
    void clearSelectedGoals();
    boolean isGoal(GoalsProvider provider);     
}
