/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.util.Comparator;
import javax.swing.event.ChangeListener;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public interface GroupProvider 
{     
    String getName();  
    Lookup.Provider getProvider();     
    DisplayNameProvider getDisplayNameProvider();
    IconProvider getIconProvider();
    ActionsProvider getActionsProvider();
    Integer getPosition();
    void addChangeListener(ChangeListener listener);
    void removeChangeListener(ChangeListener listener);
    
    public static Comparator<GroupProvider> positionComparator() 
    {
        return new Comparator<GroupProvider>() 
        {
            @Override
            public int compare(GroupProvider group1, GroupProvider group2) 
            {
                return group1.getPosition().compareTo(group2.getPosition());
            }
        };
    }    
}
