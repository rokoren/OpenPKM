/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.instapaper;

import java.util.Collection;
import java.util.Map;
import openpkm.base.SourceProvider;

/**
 *
 * @author Rok Koren
 */
public interface InstapaperProvider extends SourceProvider<InstapaperBookmark>
{
    Map<Integer, InstapaperBookmark> getBookmarksById();
    Collection<InstapaperBookmark> getBookmarks();   
    Map<Integer, InstapaperTag> getTagsById();
    Collection<InstapaperTag> getTags();      
}
