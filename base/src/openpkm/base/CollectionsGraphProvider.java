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
public interface CollectionsGraphProvider extends GraphProvider
{
    List<GtdCollection> getCollections(); 
    List<GtdCollection> getRootCollections();
    String getTreeID(GtdCollection collection);
    Collection<GtdCollection> getSelectedCollections(); 
    void clearSelectedCollections();
    void selectCollection(GtdCollection collection);
    boolean isCollection(CollectionsProvider provider);
    List<ChildrenGtdCollection> getChildrenCollections(String parentID);    
    void addRootCollection(String name, String tag, boolean calendar, String style);
    void addRootCollection(String collectionID, String name, String tag, boolean calendar, String style);          
    void removeRootCollection(GtdCollection collection);
    void addChildrenCollection(String parentID, String name, String tag, VisibilityProvider.Modifier modifier);
    void addChildrenCollection(String parentID, String collectionID, String name, String tag, VisibilityProvider.Modifier modifier);
    void removeChildrenCollection(ChildrenGtdCollection collection);   
    List<String> getTags(GtdCollection collection);
    Set<String> getTags(Collection<GtdCollection> collections);    
    
    public static boolean isTag(CollectionsGraphProvider collectionsProvider, TagsProvider tagsProvider)
    {
        if(collectionsProvider == null)
        {
            return true;
        }
        return collectionsProvider.isTag(tagsProvider);
    }     
}
