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
public interface ThoughtsGraphProvider
{
    Thought getThought(String thoughtID);
    List<Thought> getRootThoughts();  
    List<ChildrenThought> getChildrenThoughts(String parentID);
    Thought addRootThought(String text, Thought.Type type, Set<String> tags);
    ChildrenThought addChildrenThought(Thought thought, String text, Thought.Type type, VisibilityProvider.Modifier visibility, Set<String> tags);
    void selectThought(Thought thought);
    void clearSelectedThought(Thought thought);
    Collection<Thought> getSelectedThoughts();
    void clearSelectedThoughts();
    boolean isThought(ThoughtsProvider provider);
}
