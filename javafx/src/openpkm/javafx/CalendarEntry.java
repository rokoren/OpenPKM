/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.javafx;

import com.calendarfx.model.Entry;
import org.openide.loaders.DataObject;

/**
 *
 * @author Rok Koren
 */
public class CalendarEntry extends Entry<DataObject>
{
    private final CalendarEntryProvider provider;        

    public CalendarEntry(CalendarEntryProvider provider) 
    {
        super(provider.getTitle(), provider.getEntryID());
        this.provider = provider;
    } 
    
    public CalendarEntryProvider getEntryProvider()
    {
        return provider;
    }

    @Override
    public boolean matches(String searchTerm) 
    {
        if(getTitle().contains(searchTerm))
        {
            return true;
        }
        return false;
    }  

    public void modify() 
    {
        provider.setStartDate(getStartDate());
        provider.setStartTime(getStartTime());
        provider.setEndDate(getEndDate());
        provider.setEndTime(getEndTime());                       
    }     
}
