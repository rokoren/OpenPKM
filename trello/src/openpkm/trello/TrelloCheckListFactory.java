/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.trello;

import java.util.Collection;
import kong.unirest.json.JSONObject;

/**
 *
 * @author Rok Koren
 */
public interface TrelloCheckListFactory 
{
    String PROP_CHECK_LIST_ID         = "id"; 
    String PROP_CHECK_LIST_NAME       = "name";    
    String PROP_CHECK_LIST_POSITION   = "pos";  
    String PROP_CHECK_LIST_START_DATE = "startDate";     
    String PROP_CHECK_LIST_START_TIME = "startTime"; 
    String PROP_CHECK_LIST_END_DATE   = "endDate";
    String PROP_CHECK_LIST_END_TIME   = "endTime";     
    String PROP_CHECK_LIST_ITEMS      = "checkItems";      
    
    String PROP_CHECK_LIST_ITEM_ID       = "id";
    String PROP_CHECK_LIST_ITEM_NAME     = "name";        
    String PROP_CHECK_LIST_ITEM_POSITION = "pos"; 
    String PROP_CHECK_LIST_ITEM_STATE    = "state";     
       
    void reset();     
    Collection<TrelloCheckList> getCheckLists();    
    TrelloCheckList getCheckList(String checkListID);    
    void addCheckList(JSONObject json);    
    void removeCheckList(String checkListID);  
}
