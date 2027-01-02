/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.instapaper;

import java.util.Properties;
import openpkm.base.SourceFactory;
import org.json.JSONObject;
import org.openide.awt.NotificationDisplayer;

/**
 *
 * @author Rok Koren
 */
public interface InstapaperFactory extends SourceFactory<InstapaperBookmark>
{  
    InstapaperFolder getFolder(JSONObject json);
    InstapaperTag getTag(JSONObject json);
    InstapaperBookmark getBookmark(JSONObject json);
    InstapaperBookmark getBookmark(Properties props);  
    String getCategory(InstapaperBookmark bookmark);
    
    public static NotificationDisplayer.Priority getPriority(InstapaperBookmark bookmark)
    {
        if(bookmark.isLiked())
        {
            return NotificationDisplayer.Priority.NORMAL;
        }
        return NotificationDisplayer.Priority.SILENT;
    }     
}
