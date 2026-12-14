/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.javafx;

import java.time.LocalDate;

/**
 *
 * @author Rok Koren
 */
public interface CalendarFullDayEntryProvider 
{
    String getTitle();
    LocalDate getStartDate();
    void setStartDate(LocalDate date);
    LocalDate getEndDate();
    void setEndDate(LocalDate date);
    boolean isHidden();    
}
