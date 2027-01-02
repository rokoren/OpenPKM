/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.instapaper;

/**
 *
 * @author Rok Koren
 */
public interface InstapaperTag 
{
    int getTagID();
    String getName();
    void setName(String name);    
    String getSlug();
    void setSlug(String slug);        
    Integer getCount();
    void setCount(Integer count);
}
