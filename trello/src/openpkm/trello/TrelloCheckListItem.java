/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.trello;

import java.util.Arrays;
import java.util.Optional;
import kong.unirest.json.JSONObject;

/**
 *
 * @author Rok Koren
 */
public interface TrelloCheckListItem
{
    JSONObject getJson();
    String getCheckListItemID();
    String getName();
    void setName(String name);
    int getPosition(); 
    void setPosition(int position);
    State getState();
    void setState(State state);   
    
    public enum State 
    {
        INCOMPLETE("incomplete"),
        COMPLETE("complete");

        private String string;

        State(String string) 
        {
            this.string = string;
        }

        @Override
        public String toString()
        {
            return string;
        }
        
        public static Optional<State> get(String string)
        {
            return Arrays.stream(State.values())
                    .filter(state -> state.string.equalsIgnoreCase(string))
                    .findFirst();
        }     
    }      
}
