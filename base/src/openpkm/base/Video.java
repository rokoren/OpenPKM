/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

/**
 *
 * @author Rok Koren
 */
public interface Video 
{
    String PROP_TITLE        = "video.title";   
    String PROP_DESCRIPTION  = "video.description";
    String PROP_RESOLUTION   = "video.resolution";     
    String PROP_AUTHOR       = "video.author";  
    String PROP_PUBLISHER    = "video.publisher";  
    String PROP_PUBLISH_DATE = "video.publish.date";      

    Resolution getResolution();
    void setResolution(Resolution resolution);
    String getAuthor(); 
    void setAuthor(String author);   
    String getPublisher();
    void setPublisher(String publisher);
    LocalDate getPublishDate();
    void setPublishDate(LocalDate date);    
    
    public enum Resolution 
    {
        LOWEST("Lowest"),
        LOW("Low"),
        HIGH("High"),
        HIGHEST("Highest");

        private String name;       

        Resolution(String name) 
        {
            this.name = name;
        } 
        
        @Override
        public String toString()
        {
            return name;
        }
        
        public static Optional<Resolution> get(String name) {
            return Arrays.stream(Resolution.values())
                    .filter(resolution -> resolution.name.equalsIgnoreCase(name))
                    .findFirst();
        }     
    }     
}
