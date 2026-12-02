/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.time.LocalDate;

/**
 *
 * @author Rok Koren
 */
public interface Article extends TitleProvider
{     
    String PROP_TITLE        = "article.title"; 
    String PROP_AUTHOR       = "article.author";  
    String PROP_PUBLISHER    = "article.publisher";  
    String PROP_PUBLISH_DATE = "article.publish.date";      
    String PROP_LANGUAGE     = "article.language";   
    
    String getAuthor(); 
    void setAuthor(String author);   
    String getPublisher();
    void setPublisher(String publisher);
    LocalDate getPublishDate();
    void setPublishDate(LocalDate date);    
}
