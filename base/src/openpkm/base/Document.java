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
public interface Document extends TitleProviderExt, LanguageProviderExt
{
    String PROP_TITLE        = "document.title"; 
    String PROP_SUBTITLE     = "document.subtitle"; 
    String PROP_AUTHOR       = "document.author";  
    String PROP_INSTITUTION  = "document.institution";  
    String PROP_PUBLISH_DATE = "document.publish.date";  
    String PROP_LANGUAGE     = "document.language";  
    
    String getSubtitle();
    void setSubtitle(String subtitle);  
    String getAuthor();
    void setAuthor(String author);
    String getInstitution();
    void setInstitution(String institution);
    LocalDate getPublishDate();
    void setPublishDate(LocalDate date);    
}
