/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.io.IOException;
import java.io.OutputStream;

/**
 *
 * @author Rok Koren
 */
public interface SourceFactory<T extends Source> 
{
    String CATEGORY_LINK    = "Link-Category-Name";
    String CATEGORY_ARTICLE = "Article-Category-Name";
    String CATEGORY_VIDEO   = "Video-Category-Name";    
    
    public enum DataGroup 
    {
        BOOKS,
        ARTICLES,
        DOCUMENTS,
        NOTES,
        LINKS,
        PICTURES,
        VIDEOS,      
        TASKS,        
        CHANNELS,
        READ_LATER,
        WATCH_LATER,
        RECYCLE_BIN;   
    }   

    DataGroup getDataGroup(T source);    
    void save(T source, OutputStream os, String comments) throws IOException;    
}
