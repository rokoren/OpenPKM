/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

/**
 *
 * @author Rok Koren
 */
public interface Task extends Source, StateSupport, PropertiesProvider, TitleProviderExt, DescriptionProviderExt
{
    String getTaskID(); 
    boolean isDone();
    void setDone(boolean achieved);   
    LocalDate getStartDate();
    void setStartDate(LocalDate date);  
    LocalDate getEndDate();
    void setEndDate(LocalDate date);   
    
    public enum Energy 
    {
        SHORT_TERM("Short Term"),
        MID_TERM("Mid Term"),
        LONG_TERM("Long Term"),
        LIFE("Life");

        private String string;

        Energy(String string) 
        {
            this.string = string;
        }

        @Override
        public String toString() {
            return string;
        }
        
        public static Optional<Energy> get(String string) {
            return Arrays.stream(Energy.values())
                    .filter(level -> level.string.equalsIgnoreCase(string))
                    .findFirst();
        }     
    }      
}
