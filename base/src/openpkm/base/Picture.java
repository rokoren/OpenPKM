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
public interface Picture 
{
    String PROP_TITLE        = "picture.title";
    String PROP_DESCRIPTION  = "picture.description";
    String PROP_AUTHOR       = "picture.author";  
    String PROP_PUBLISHER    = "picture.publisher";  
    String PROP_PUBLISH_DATE = "picture.publish.date";      

    String getAuthor(); 
    void setAuthor(String author);   
    String getPublisher();
    void setPublisher(String publisher);
    LocalDate getPublishDate();
    void setPublishDate(LocalDate date);     
}
