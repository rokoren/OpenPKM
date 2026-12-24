/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.raindrop;

import java.time.LocalDateTime;
import java.util.List;
import openpkm.base.PropertiesProvider;
import openpkm.base.RecycleBinProvider;
import openpkm.base.Source;
import openpkm.base.StateSupport;
import openpkm.base.TitleProviderExt;

/**
 *
 * @author Rok Koren
 */
public interface Raindrop extends Source, TitleProviderExt, StateSupport, PropertiesProvider, RecycleBinProvider
{ 
    String TYPE_LINK        = "link";
    String TYPE_ARTICLE     = "article";
    String TYPE_DOCUMENT    = "document";    
    String TYPE_BOOK        = "book";
    String TYPE_VIDEO       = "video";    
    
    String PROP_ID            = "raindrop.id";
    String PROP_TYPE          = "raindrop.type";
    String PROP_TITLE         = "raindrop.title";
    String PROP_USER_ID       = "raindrop.user.id";
    String PROP_CREATOR_ID    = "raindrop.creator.id";
    String PROP_COLLECTION_ID = "raindrop.collection.id";    
    String PROP_LINK          = "raindrop.link";
    String PROP_EXCERPT       = "raindrop.excerpt";
    String PROP_NOTE          = "raindrop.note";
    String PROP_RAINDROP_TAGS = "raindrop.tags";
    String PROP_COVER         = "raindrop.cover";
    String PROP_IMPORTANT     = "raindrop.important";
    String PROP_REMOVED       = "raindrop.removed";
    String PROP_REMINDER      = "raindrop.reminder";
    String PROP_CREATED       = "raindrop.created";
    String PROP_LAST_UPDATE   = "raindrop.last.update";
    String PROP_HIGHLIGHTS    = "raindrop.highlights";
    String PROP_DOMAIN        = "raindrop.domain";
    String PROP_FILE_NAME     = "raindrop.file.name";
    String PROP_FILE_SIZE     = "raindrop.file.size";
    String PROP_FILE_TYPE     = "raindrop.file.type";     
    
    String getLink();
    void setLink(String link);
    String getType();
    void setType(String type);
    String getExcerpt();
    void setExcerpt(String excerpt);
    String getNote();
    void setNote(String note);
    String getRaindropTags();
    void setRaindropTags(String tags);
    RaindropUser getUser();
    String getCover();
    void setCover(String cover);
    boolean isImportant();
    void setImportant(boolean important);
    boolean isRemoved();
    void setRemoved(boolean removed);
    LocalDateTime getReminder();
    void setReminder(LocalDateTime reminder);
    LocalDateTime getLastUpdate();
    void setLastUpdate(LocalDateTime lastUpdate);
    List<String> getHighlights();
    String getDomain();
    void setDomain(String domain);
    RaindropUser getCreator();
    RaindropCollection getCollection();
    void setCollection(RaindropCollection collection);      
}
