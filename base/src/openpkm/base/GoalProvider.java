/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.util.Set;

/**
 *
 * @author Rok Koren
 */
public interface GoalProvider extends ChangeSupportProvider
{
    Goal getGoal();
    GoalsGraphProvider getProvider();    
    boolean isGoalSelected();    
    void setGoalSelected(boolean selected);    
    Goal addChildrenGoal(String name, String description, Goal.Level level, Goal.Priority priority, VisibilityProvider.Modifier visibility, Set<String> tags);    
}
