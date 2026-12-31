/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.instapaper;

import java.util.Comparator;

/**
 *
 * @author Rok Koren
 */
public interface InstapaperFolder
{
    int getFolderID();
    String getTitle();
    void setTitle(String title);
    Integer getPosition();
    void setPosition(Integer position);
    boolean isPublic();
    void setPublic(boolean isPublic);
    
    public static Comparator<InstapaperFolder> positionComparator() 
    {
        return new Comparator<InstapaperFolder>() 
        {
            @Override
            public int compare(InstapaperFolder folder1, InstapaperFolder folder2) 
            {
                return folder1.getPosition().compareTo(folder2.getPosition());
            }
        };
    }      
}
