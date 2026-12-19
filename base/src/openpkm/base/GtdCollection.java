/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.util.Comparator;

/**
 *
 * @author Rok Koren
 */
public interface GtdCollection 
{
    String getCollectionID();
    String getName();
    void setName(String name); 
    VisibilityProvider.Modifier getVisibility();
    void setVisibility(VisibilityProvider.Modifier visibility);
    String getTag();
    void setTag(String tag);
    
    public static Comparator<GtdCollection> nameComparator() 
    {
        return new Comparator<GtdCollection>() 
        {
            @Override
            public int compare(GtdCollection collection1, GtdCollection collection2) 
            {
                return collection1.getName().compareTo(collection2.getName());
            }
        };
    }     
}
