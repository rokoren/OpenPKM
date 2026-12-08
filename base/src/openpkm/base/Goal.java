/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

/**
 *
 * @author Rok Koren
 */
public interface Goal
{    
    String getGoalID();
    String getProjectID();
    String getName();
    void setName(String name);  
    String getDescription();
    void setDescription(String description);     
    Level getLevel();
    void setLevel(Level level);
    boolean isAchieved();
    void setAchieved(boolean achieved);
    LocalDate getAchievedDate();
    void setAchievedDate(LocalDate date);           
    
    public enum Level 
    {
        SHORT_TERM("Short Term"),
        MID_TERM("Mid Term"),
        LONG_TERM("Long Term"),
        LIFE("Life");

        private String string;

        Level(String string) 
        {
            this.string = string;
        }

        @Override
        public String toString() {
            return string;
        }
        
        public static Optional<Level> get(String string) {
            return Arrays.stream(Level.values())
                    .filter(level -> level.string.equalsIgnoreCase(string))
                    .findFirst();
        }     
    } 
    
    public static Comparator<Goal> nameComparator() 
    {
        return new Comparator<Goal>() 
        {
            @Override
            public int compare(Goal goal1, Goal goal2) 
            {
                return goal1.getName().compareTo(goal2.getName());
            }
        };
    }      
}
