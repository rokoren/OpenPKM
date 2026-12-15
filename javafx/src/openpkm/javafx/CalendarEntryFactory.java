/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.javafx;

import java.util.List;
import javax.swing.event.ChangeListener;

/**
 *
 * @author Rok Koren
 */
public interface CalendarEntryFactory
{
    String PROP_ENTRY_START_DATE = "startDate";     
    String PROP_ENTRY_START_TIME = "startTime"; 
    String PROP_ENTRY_END_DATE   = "endDate";
    String PROP_ENTRY_END_TIME   = "endTime";     
    
    List<CalendarEntryProvider> getEntries();   
    boolean isCalendarEntryProperty(String name);
    void addListener(ChangeListener listener);
    void removeListener(ChangeListener listener);      
}
