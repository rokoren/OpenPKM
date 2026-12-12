/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.trello;

import java.util.Comparator;

/**
 *
 * @author Rok Koren
 */
public interface TrelloAttachment
{
    String getAttachmentID();
    String getUrl();
    String getName();    
    String getMimeType(); 
    String getLink();
    String getAuthorization();
    int getPosition(); 
    
    public static Comparator<TrelloAttachment> positionComparator() 
    {
        return new Comparator<TrelloAttachment>() 
        {
            @Override
            public int compare(TrelloAttachment attachment1, TrelloAttachment attachment2) 
            {
                Integer position1 = Integer.valueOf(attachment1.getPosition());
                Integer position2 = Integer.valueOf(attachment2.getPosition());
                return position1.compareTo(position2);      
            }
        };
    }          
}
