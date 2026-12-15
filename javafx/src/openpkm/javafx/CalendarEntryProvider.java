/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.javafx;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author Rok Koren
 */
public interface CalendarEntryProvider
{        
    String getEntryID();
    String getTitle();    
    LocalDate getStartDate();
    void setStartDate(LocalDate date);    
    LocalTime getStartTime();
    void setStartTime(LocalTime time);        
    LocalDate getEndDate();
    void setEndDate(LocalDate date);    
    LocalTime getEndTime();
    void setEndTime(LocalTime time);          
    boolean isFullDay();
    boolean isHidden(); 
}
