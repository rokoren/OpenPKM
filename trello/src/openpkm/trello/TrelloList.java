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
public interface TrelloList
{
    String getBoardID();  
    String getListID();
    String getListName();
    Integer getListPosition();  

    public static Comparator<TrelloList> nameComparator() 
    {
        return new Comparator<TrelloList>() 
        {
            @Override
            public int compare(TrelloList list1, TrelloList list2) 
            {
                return list1.getListName().compareTo(list2.getListName());
            }
        };
    } 
}
