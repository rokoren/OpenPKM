/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.trello;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.event.ChangeListener;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONException;
import kong.unirest.json.JSONObject;
import openpkm.javafx.CalendarEntryItem;
import openpkm.javafx.CalendarEntryProvider;
import openpkm.javafx.CalendarEntryProviderExt;
import openpkm.javafx.CalendarProvider;
import openpkm.trello.TrelloAccount;
import openpkm.trello.TrelloAccountsProvider;
import openpkm.trello.TrelloCard;
import openpkm.trello.TrelloCheckList;
import openpkm.trello.TrelloCheckListFactory;
import openpkm.trello.TrelloCheckListItem;
import openpkm.trello.TrelloService;
import org.openide.util.ChangeSupport;
import org.openide.util.Lookup;
import openpkm.javafx.CalendarEntryFactory;

/**
 *
 * @author Rok Koren
 */
public class TrelloCheckListFactoryImpl implements TrelloCheckListFactory, CalendarEntryFactory
{
    private static final Logger LOG = Logger.getLogger(TrelloCheckListFactory.class.getName()); 
    
    private final TrelloCard card;
    private final CalendarProvider calendarProvider;
    private final ChangeSupport changeSupport;
    
    private Map<String, TrelloCheckListImpl> checklists;    
    private JSONArray jsons1, jsons2;

    public TrelloCheckListFactoryImpl(TrelloCard card, CalendarProvider calendarProvider)
    {
        this.card = card;
        this.calendarProvider = calendarProvider;
        if(card.getCheckLists() == null)
        {
            jsons1 = new JSONArray();
        }
        else
        {
            jsons1 = new JSONArray(card.getCheckLists());            
        }
        if(calendarProvider.getCalendarEntries() == null)
        {
            jsons2 = new JSONArray();
        }
        else
        {
            jsons2 = new JSONArray(calendarProvider.getCalendarEntries());            
        }        
        changeSupport = new ChangeSupport(card);
    }  
    
    @Override
    public boolean isCalendarEntryProperty(String name)
    {
        if(name.equals(PROP_ENTRY_START_DATE))
        {
            return true;
        }
        if(name.equals(PROP_ENTRY_START_TIME))
        {
            return true;
        }   
        if(name.equals(PROP_ENTRY_END_DATE))
        {
            return true;
        }
        if(name.equals(PROP_ENTRY_END_TIME))
        {
            return true;
        }          
        return false;
    }
    
    @Override
    public void addListener(ChangeListener listener)
    {
        changeSupport.addChangeListener(listener);
    }
    
    @Override
    public void removeListener(ChangeListener listener)
    {
        changeSupport.removeChangeListener(listener);
    }    
    
    private synchronized Map<String, TrelloCheckListImpl> getChecklistsById()
    {
        if(checklists == null)
        {
            checklists = new HashMap();
            for(int i=0; i<jsons1.length(); i++)
            {
                JSONObject json1 = jsons1.getJSONObject(i);
                JSONObject json2 = null;
                try
                {
                    json2 = jsons2.getJSONObject(i);                      
                }
                catch(JSONException e)
                {
                    LOG.fine(e.getMessage());
                    json2 = new JSONObject();
                    jsons2.put(json2);
                }              
                TrelloCheckListImpl checkList = new TrelloCheckListImpl(json1, json2);
                checklists.put(checkList.getCheckListID(), checkList);
            }             
        }
        return checklists;
    }
    
    @Override
    public synchronized void reset()
    {
        checklists = null;
        jsons1 = new JSONArray(card.getCheckLists());
        jsons2 = new JSONArray(calendarProvider.getCalendarEntries());
        changeSupport.fireChange();
    }    
    
    @Override
    public Collection<TrelloCheckListImpl> getCheckLists()
    {
        return Collections.unmodifiableCollection(getChecklistsById().values());
    }
    
    @Override
    public TrelloCheckList getCheckList(String checkListID)
    {
        return getChecklistsById().get(checkListID);
    }
    
    @Override
    public void addCheckList(JSONObject json1)
    {
        JSONObject json2 = new JSONObject();
        TrelloCheckListImpl checkList = new TrelloCheckListImpl(json1, json2);
        getChecklistsById().put(checkList.getCheckListID(), checkList);
        jsons1.put(json1);
        jsons2.put(json2);
        card.setCheckLists(jsons1.toString()); 
        calendarProvider.setCalendarEntries(jsons2.toString());       
    }
    
    @Override
    public void removeCheckList(String checkListID)
    {
        getChecklistsById().remove(checkListID);
        jsons1 = new JSONArray();
        jsons2 = new JSONArray();
        for(TrelloCheckListImpl checkList : getCheckLists())
        {
            jsons1.put(checkList.getJson1());
            jsons2.put(checkList.getJson2());
        }                        
        card.setCheckLists(jsons1.toString());
        calendarProvider.setCalendarEntries(jsons2.toString());
    }    

    @Override
    public List<CalendarEntryProvider> getEntries() 
    {
        Collection<TrelloCheckListImpl> checkLists = getCheckLists();
        if(!checkLists.isEmpty())
        {
            List<CalendarEntryProvider> entries = new ArrayList<>(); 
            for(TrelloCheckList checkList : checkLists)
            {
                if(checkList instanceof CalendarEntryProvider provider)
                {
                    entries.add(provider);
                }
            }
            return entries;
        }        
        return Collections.EMPTY_LIST;
    }
    
    private final class TrelloCheckListImpl extends PropertyChangeSupport implements TrelloCheckList, CalendarEntryProviderExt, PropertyChangeListener
    {
        private final JSONObject json1;  
        private final JSONObject json2; 
        
        private Map<String, TrelloCheckListItem> items;
        
        public TrelloCheckListImpl(JSONObject json1, JSONObject json2)
        {
            super(card);
            this.json1 = json1; 
            this.json2 = json2; 
            addPropertyChangeListener(this);
        } 
        
        private synchronized Map<String, TrelloCheckListItem> getItemsById()
        {
            if(items == null)
            {
                items = new HashMap<>();
                JSONArray jsons = json1.getJSONArray(PROP_CHECK_LIST_ITEMS);
                for(int i=0; i<jsons.length(); i++)
                {
                    JSONObject json = jsons.getJSONObject(i);
                    TrelloCheckListItem item = new TrelloCheckListItemImpl(json);
                    items.put(item.getCheckListItemID(), item);
                }                 
            }
            return items;
        }
        
        public JSONObject getJson1()
        {
            return json1;
        }
        
        public JSONObject getJson2()
        {
            return json1;
        }        
        
        @Override
        public String getCheckListID() 
        {
            return json1.getString(PROP_CHECK_LIST_ID);
        } 
        
        @Override
        public String getName() 
        {
            return json1.getString(PROP_CHECK_LIST_NAME);
        }         
                
        @Override
        public void setName(String name) 
        {
            String oldValue = getName();
            json1.put(PROP_CHECK_LIST_NAME, name);
            firePropertyChange(PROP_CHECK_LIST_NAME, oldValue, name);
        }        

        @Override
        public int getPosition() 
        {
            return json1.getInt(PROP_CHECK_LIST_POSITION);
        }
        
        @Override
        public void setPosition(int position) 
        {
            int oldValue = getPosition();
            json1.put(PROP_CHECK_LIST_POSITION, position);
            firePropertyChange(PROP_CHECK_LIST_POSITION, oldValue, position);
        } 
        
        @Override
        public LocalDate getStartDate() 
        {
            if(json2.has(PROP_ENTRY_START_DATE))
            {
                String string = json2.getString(PROP_ENTRY_START_DATE);
                if(string != null)
                {
                    return LocalDate.parse(string, DateTimeFormatter.ISO_DATE);
                }
            }
            return LocalDate.now();            
        }

        @Override
        public void setStartDate(LocalDate date) 
        {
            LocalDate oldValue = getStartDate();
            if(date == null)
            {
                json2.remove(PROP_ENTRY_START_DATE);
            }
            else
            {
                json2.put(PROP_ENTRY_START_DATE, date.format(DateTimeFormatter.ISO_DATE));
            }
            firePropertyChange(PROP_ENTRY_START_DATE, oldValue, date);
        }          

        @Override
        public LocalTime getStartTime() 
        {
            if(json2.has(PROP_ENTRY_START_TIME))
            {
                String string = json2.getString(PROP_ENTRY_START_TIME);
                if(string != null)
                {
                    return LocalTime.parse(string, DateTimeFormatter.ISO_TIME);
                }
            }
            return LocalTime.now();
        } 
        
        @Override
        public void setStartTime(LocalTime time)
        {
            LocalTime oldValue = getStartTime();
            if(time == null)
            {
                json2.remove(PROP_ENTRY_START_TIME);               
            }
            else        
            {
                json2.put(PROP_ENTRY_START_TIME, time.format(DateTimeFormatter.ISO_TIME)); 
            }
            firePropertyChange(PROP_ENTRY_START_TIME, oldValue, time); 
        } 
        
        @Override
        public LocalDate getEndDate() 
        {
            if(json2.has(PROP_ENTRY_END_DATE))
            {
                String string = json2.getString(PROP_ENTRY_END_DATE);
                if(string != null)
                {
                    return LocalDate.parse(string, DateTimeFormatter.ISO_DATE);
                }
            }
            return getStartDate();            
        }

        @Override
        public void setEndDate(LocalDate date) 
        {
            LocalDate oldValue = getEndDate();
            if(date == null)
            {
                json2.remove(PROP_ENTRY_END_DATE);
            }
            else
            {
                json2.put(PROP_ENTRY_END_DATE, date.format(DateTimeFormatter.ISO_DATE));
            }
            firePropertyChange(PROP_ENTRY_END_DATE, oldValue, date);
        }         

        @Override
        public LocalTime getEndTime() 
        {
            if(json2.has(PROP_ENTRY_END_TIME))
            {
                String string = json2.getString(PROP_ENTRY_END_TIME);
                if(string != null)
                {
                    return LocalTime.parse(string, DateTimeFormatter.ISO_TIME);
                }
            }
            return getStartTime().plusHours(1);
        } 
        
        @Override
        public void setEndTime(LocalTime time)
        {
            LocalTime oldValue = getStartTime();
            if(time == null)
            {
                json2.remove(PROP_ENTRY_END_TIME);               
            }
            else        
            {
                json2.put(PROP_ENTRY_END_TIME, time.format(DateTimeFormatter.ISO_TIME)); 
            }
            firePropertyChange(PROP_ENTRY_END_TIME, oldValue, time);             
        } 
        
        @Override
        public String getEntryID() 
        {
            return getCheckListID();
        }

        @Override
        public String getTitle() 
        {
            return getName();
        }

        @Override
        public boolean isFullDay() 
        {
            return false;
        }

        @Override
        public boolean isHidden() 
        {
            return false;
        }    
        
        @Override
        public List<CalendarEntryItem> getEntryItems()
        {
            Collection<TrelloCheckListItem> items = getItems();
            if(!items.isEmpty())
            {
                List<CalendarEntryItem> entryItems = new ArrayList<>();
                for(TrelloCheckListItem item : items)
                {
                    if(item instanceof CalendarEntryItem entryItem)
                    {
                        entryItems.add(entryItem);
                    }
                }
                return entryItems;
            }            
            return Collections.EMPTY_LIST;
        }

        @Override
        public Collection<TrelloCheckListItem> getItems() 
        {
            return Collections.unmodifiableCollection(getItemsById().values());
        }
        
        @Override
        public void addItem(JSONObject json)
        {
            TrelloCheckListItem item = new TrelloCheckListItemImpl(json);
            getItemsById().put(item.getCheckListItemID(), item);
            JSONArray jsons = json.getJSONArray(PROP_CHECK_LIST_ITEMS);
            jsons.put(json);
            card.setCheckLists(jsons.toString());  
        }
        
        @Override
        public void removeItem(String itemID)
        {
            getItemsById().remove(itemID);
            jsons1 = new JSONArray();
            for(TrelloCheckListItem item : getItems())
            {
                jsons1.put(item.getJson());
            }                        
            card.setCheckLists(jsons1.toString());            
        }

        @Override
        public void propertyChange(PropertyChangeEvent evt) 
        {
            if(isCalendarEntryProperty(evt.getPropertyName()))
            {
                calendarProvider.setCalendarEntries(jsons2.toString());
            }
            else
            {
                card.setCheckLists(jsons1.toString());                
            }
        }
    }
    
    private final class TrelloCheckListItemImpl extends PropertyChangeSupport implements TrelloCheckListItem, CalendarEntryItem, PropertyChangeListener
    {
        private final JSONObject json;         
        
        public TrelloCheckListItemImpl(JSONObject json)
        {
            super(json);
            this.json = json; 
            addPropertyChangeListener(this);
        }   
        
        @Override
        public JSONObject getJson()
        {
            return json;
        }
        
        @Override
        public String getCheckListItemID() 
        {
            return json.getString(PROP_CHECK_LIST_ITEM_ID);
        }  
        
        @Override
        public String getName() 
        {
            return json.getString(PROP_CHECK_LIST_ITEM_NAME);
        }         
                
        @Override
        public void setName(String name) 
        {
            String oldValue = getName();
            json.put(PROP_CHECK_LIST_ITEM_NAME, name);
            firePropertyChange(PROP_CHECK_LIST_ITEM_NAME, oldValue, name);
        }        

        @Override
        public int getPosition() 
        {
            return json.getInt(PROP_CHECK_LIST_ITEM_POSITION);
        }
        
        @Override
        public void setPosition(int position) 
        {
            int oldValue = getPosition();
            json.put(PROP_CHECK_LIST_ITEM_POSITION, position);
            firePropertyChange(PROP_CHECK_LIST_ITEM_POSITION, oldValue, position);
        }  
        
        @Override
        public State getState()
        {
            if(!json.isNull(PROP_CHECK_LIST_ITEM_STATE))
            {
                Optional<State> state = State.get(json.getString(PROP_CHECK_LIST_ITEM_STATE));
                if(state.isPresent())
                {
                    return state.get();
                }
            }
            return null;
        }
        
        @Override
        public void setState(State state)
        {
            State oldValue = getState();
            json.put(PROP_CHECK_LIST_ITEM_STATE, state.toString());
            firePropertyChange(PROP_CHECK_LIST_ITEM_STATE, oldValue, state);
        }

        @Override
        public void propertyChange(PropertyChangeEvent evt)
        {
            card.setCheckLists(jsons1.toString());
            
            if(evt.getPropertyName().equals(PROP_CHECK_LIST_ITEM_STATE))
            {  
                TrelloAccountsProvider accountProvider = Lookup.getDefault().lookup(TrelloAccountsProvider.class);
                if(accountProvider != null)
                {
                    TrelloAccount account = accountProvider.getAccount(card);  
                    if(account != null)
                    {  
                         TrelloService service = Lookup.getDefault().lookup(TrelloService.class);
                         int status = service.setCheckListItemState(card, this, account);
                         LOG.info("Trello checklist item state change status: " + status);
                    }  
                }                
            }
        }

        @Override
        public String getText() 
        {
            return getName();
        }

        @Override
        public boolean isSelected() 
        {
            State state = getState();
            if(state != null)
            {
                return state == State.COMPLETE;
            }
            return false;
        }

        @Override
        public void setSelected(boolean selected) 
        {
            if(selected)
            {
                setState(State.COMPLETE);
            }
            else
            {
                setState(State.INCOMPLETE);                
            }
        }
    }
}
