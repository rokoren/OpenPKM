/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.javafx;

/**
 *
 * @author Rok Koren
 */
public interface CalendarEntryProvider2 extends CalendarEntryProvider
{
    String PROP_CALENDAR_ENTRIES = "calendar.entries"; 
    
    void setCalendarEntries(String calendarEntries);     
    CalendarEntryFactory getCalendarEntryFactory();    
    String getCalendarEntries();    
}
