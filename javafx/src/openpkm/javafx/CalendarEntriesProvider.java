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
public interface CalendarEntriesProvider
{
    List<CalendarEntryProvider> getEntries();    
    void addListener(ChangeListener listener);
    void removeListener(ChangeListener listener);      
}
