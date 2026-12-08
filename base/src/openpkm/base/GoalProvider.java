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
    boolean isSelected();    
    void setSelected(boolean selected);    
    Goal addChildrenGoal(String projectID, String name, Goal.Level level, Set<String> tags, Set<Topic> topics);    
}
