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
public interface ThoughtProvider extends ChangeSupportProvider
{
    Thought getThought();
    ThoughtsGraphProvider getProvider();
    Thought addChildrenThought(String text, Thought.Type type, VisibilityProvider.Modifier visibility, Set<String> tags);
    boolean isSelected();    
    void setSelected(boolean selected);
}
