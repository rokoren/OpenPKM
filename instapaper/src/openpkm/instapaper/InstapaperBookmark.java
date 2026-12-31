/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.instapaper;

import java.time.LocalDateTime;
import openpkm.base.DescriptionProviderExt;
import openpkm.base.PropertiesProvider;
import openpkm.base.RecycleBinProvider;
import openpkm.base.Source;
import openpkm.base.StateSupport;
import openpkm.base.TitleProviderExt;

/**
 *
 * @author Rok Koren
 */
public interface InstapaperBookmark extends Source, TitleProviderExt, DescriptionProviderExt, StateSupport, PropertiesProvider, RecycleBinProvider
{
    int CATEGORY_ARTICLE  = 0;
    int CATEGORY_EMAIL    = 1;
    int CATEGORY_VIDEO    = 2;
    int CATEGORY_PDF      = 3;
    int CATEGORY_SOCIAL   = 4;
    int CATEGORY_TEXT     = 5;
    int CATEGORY_MARKDOWN = 6;
    
    int getBookmarkID();
    int getCategory();    
    String getUrl();
    void setUrl(String url);
    String getImage();
    void setImage(String image);
    boolean isLiked();
    void setLiked(boolean liked);
    boolean isArchived();
    void setArchived(boolean archived);
    LocalDateTime getTimeSaved();
    void setTimeSaved(LocalDateTime time);
    LocalDateTime getTimePublished();
    void setTimePublished(LocalDateTime time);
    String getAuthor();
    void setAuthor(String author);
    Integer getFolderID();
    void setFolderID(Integer folderID);
    String getBookmarkTags();
    void setBookmarkTags(String tags);
    String getProgress();
    void setProgress(String progress);
}
