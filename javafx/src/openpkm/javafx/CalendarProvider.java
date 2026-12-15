/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.javafx;

import com.calendarfx.model.Calendar.Style;

/**
 *
 * @author Rok Koren
 */
public interface CalendarProvider 
{
    String PROP_CALENDAR_ENTRIES = "calendar.entries"; 
    
    String getTitle();
    Style getStyle();
    boolean isCalendar();
    String getCalendarEntries();
    void setCalendarEntries(String calendarEntries);     
    CalendarEntryFactory getCalendarEntryFactory();
}
