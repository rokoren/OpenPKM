/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.raindrop;

import java.util.Collection;
import java.util.Map;
import openpkm.base.InstapaperBookmark;
import openpkm.base.SourceProvider;

/**
 *
 * @author Rok Koren
 */
public interface InstapaperProvider extends SourceProvider<InstapaperBookmark>
{
    Map<String, InstapaperBookmark> getBookmarksById();
    Collection<InstapaperBookmark> getBookmarks();    
}
