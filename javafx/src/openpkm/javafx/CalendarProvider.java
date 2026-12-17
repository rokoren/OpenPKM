/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.javafx;

import com.calendarfx.model.Calendar.Style;
import java.util.Arrays;
import java.util.Optional;

/**
 *
 * @author Rok Koren
 */
public interface CalendarProvider 
{    
    String getTitle();
    CalendarStyle getStyle();
    
    public enum CalendarStyle 
    {
        STYLE_1("Style 1", Style.STYLE1),
        STYLE_2("Style 2", Style.STYLE2),
        STYLE_3("Style 3", Style.STYLE3),
        STYLE_4("Style 4", Style.STYLE4),
        STYLE_5("Style 5", Style.STYLE5),
        STYLE_6("Style 6", Style.STYLE6),
        STYLE_7("Style 7", Style.STYLE7);

        private String name;
        private Style style;

        CalendarStyle(String name, Style style) 
        {
            this.name = name;
            this.style = style;
        }
        
        public Style getStyle()
        {
            return style;
        }

        @Override
        public String toString() 
        {
            return name;
        }        
        
        public static Optional<CalendarStyle> get(String name) {
            return Arrays.stream(CalendarStyle.values())
                    .filter(style -> style.name.equalsIgnoreCase(name))
                    .findFirst();
        }     
    }      
}
