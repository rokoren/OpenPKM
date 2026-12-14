/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.trello;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import kong.unirest.json.JSONObject;

/**
 *
 * @author Rok Koren
 */
public interface TrelloCheckList
{
    String getCheckListID();
    String getName();
    void setName(String name);
    int getPosition(); 
    void setPosition(int position);
    LocalDate getStartDate();
    void setStartDate(LocalDate date);
    LocalTime getStartTime();
    void setStartTime(LocalTime time);
    LocalDate getEndDate();
    void setEndDate(LocalDate date);    
    LocalTime getEndTime();
    void setEndTime(LocalTime time);       
    Collection<TrelloCheckListItem> getItems();
    void addItem(JSONObject json);
    void removeItem(String itemID);
    JSONObject getJson();
}
