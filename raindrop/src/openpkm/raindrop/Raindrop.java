/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.raindrop;

import java.time.LocalDateTime;
import java.util.List;
import openpkm.base.PropertiesProvider;
import openpkm.base.Source;
import openpkm.base.StateSupport;
import openpkm.base.TitleProviderExt;
import openpkm.base.WorkflowProvider;

/**
 *
 * @author Rok Koren
 */
public interface Raindrop extends Source, TitleProviderExt, StateSupport, PropertiesProvider, WorkflowProvider
{ 
    String TYPE_LINK     = "link";
    String TYPE_ARTICLE  = "article";
    String TYPE_DOCUMENT = "document";    
    String TYPE_BOOK     = "book";
    String TYPE_VIDEO    = "video";       
    
    String getLink();
    void setLink(String link);
    String getType();
    void setType(String type);
    String getExcerpt();
    void setExcerpt(String excerpt);
    String getNote();
    void setNote(String note);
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
