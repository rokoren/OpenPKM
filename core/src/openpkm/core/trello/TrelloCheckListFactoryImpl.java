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
import kong.unirest.json.JSONObject;
import openpkm.javafx.CalendarEntriesProvider;
import openpkm.javafx.CalendarEntryItem;
import openpkm.javafx.CalendarEntryProvider;
import openpkm.javafx.CalendarEntryProviderExt;
import openpkm.trello.TrelloAccount;
import openpkm.trello.TrelloAccountsProvider;
import openpkm.trello.TrelloCard;
import openpkm.trello.TrelloCheckList;
import openpkm.trello.TrelloCheckListFactory;
import openpkm.trello.TrelloCheckListItem;
import openpkm.trello.TrelloService;
import org.openide.util.ChangeSupport;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public class TrelloCheckListFactoryImpl implements TrelloCheckListFactory, CalendarEntriesProvider
{
    private static final Logger LOG = Logger.getLogger(TrelloCheckListFactory.class.getName()); 
    
    private final TrelloCard card;
    private final ChangeSupport changeSupport;
    
    private Map<String, TrelloCheckList> checklists;    
    private JSONArray jsons;

    public TrelloCheckListFactoryImpl(TrelloCard card) {
        this.card = card;
        if(card.getCheckLists() == null)
        {
            jsons = new JSONArray();
        }
        else
        {
            jsons = new JSONArray(card.getCheckLists());            
        }
        changeSupport = new ChangeSupport(card);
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
    
    private synchronized Map<String, TrelloCheckList> getChecklistsById()
    {
        if(checklists == null)
        {
            checklists = new HashMap();
            for(int i=0; i<jsons.length(); i++)
            {
                JSONObject json = jsons.getJSONObject(i);
                TrelloCheckList checkList = new TrelloCheckListImpl(json);
                checklists.put(checkList.getCheckListID(), checkList);
            }             
        }
        return checklists;
    }
    
    @Override
    public synchronized void reset()
    {
        checklists = null;
        jsons = new JSONArray(card.getCheckLists());
        changeSupport.fireChange();
    }    
    
    @Override
    public Collection<TrelloCheckList> getCheckLists()
    {
        return Collections.unmodifiableCollection(getChecklistsById().values());
    }
    
    @Override
    public TrelloCheckList getCheckList(String checkListID)
    {
        return getChecklistsById().get(checkListID);
    }
    
    @Override
    public void addCheckList(JSONObject json)
    {
        TrelloCheckList checkList = new TrelloCheckListImpl(json);
        getChecklistsById().put(checkList.getCheckListID(), checkList);
        jsons.put(json);
        card.setCheckLists(jsons.toString());       
    }
    
    @Override
    public void removeCheckList(String checkListID)
    {
        getChecklistsById().remove(checkListID);
        jsons = new JSONArray();
        for(TrelloCheckList checkList : getCheckLists())
        {
            jsons.put(checkList.getJson());
        }                        
        card.setCheckLists(jsons.toString());
    }    

    @Override
    public List<CalendarEntryProvider> getEntries() 
    {
        Collection<TrelloCheckList> checkLists = getCheckLists();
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
        private final JSONObject json;  
        
        private Map<String, TrelloCheckListItem> items;
        
        public TrelloCheckListImpl(JSONObject json)
        {
            super(json);
            this.json = json; 
            addPropertyChangeListener(this);
        } 
        
        private synchronized Map<String, TrelloCheckListItem> getItemsById()
        {
            if(items == null)
            {
                items = new HashMap<>();
                JSONArray jsons = json.getJSONArray(PROP_CHECK_LIST_ITEMS);
                for(int i=0; i<jsons.length(); i++)
                {
                    JSONObject json = jsons.getJSONObject(i);
                    TrelloCheckListItem item = new TrelloCheckListItemImpl(json);
                    items.put(item.getCheckListItemID(), item);
                }                 
            }
            return items;
        }
        
        @Override
        public JSONObject getJson()
        {
            return json;
        }
        
        @Override
        public String getCheckListID() 
        {
            return json.getString(PROP_CHECK_LIST_ID);
        } 
        
        @Override
        public String getName() 
        {
            return json.getString(PROP_CHECK_LIST_NAME);
        }         
                
        @Override
        public void setName(String name) 
        {
            String oldValue = getName();
            json.put(PROP_CHECK_LIST_NAME, name);
            firePropertyChange(PROP_CHECK_LIST_NAME, oldValue, name);
        }        

        @Override
        public int getPosition() 
        {
            return json.getInt(PROP_CHECK_LIST_POSITION);
        }
        
        @Override
        public void setPosition(int position) 
        {
            int oldValue = getPosition();
            json.put(PROP_CHECK_LIST_POSITION, position);
            firePropertyChange(PROP_CHECK_LIST_POSITION, oldValue, position);
        } 
        
        @Override
        public LocalDate getStartDate() 
        {
            if(json.has(PROP_CHECK_LIST_START_DATE))
            {
                String string = json.getString(PROP_CHECK_LIST_START_DATE);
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
                json.remove(PROP_CHECK_LIST_START_DATE);
            }
            else
            {
                json.put(PROP_CHECK_LIST_START_DATE, date.format(DateTimeFormatter.ISO_DATE));
            }
            firePropertyChange(PROP_CHECK_LIST_START_DATE, oldValue, date);
        }          

        @Override
        public LocalTime getStartTime() 
        {
            if(json.has(PROP_CHECK_LIST_START_TIME))
            {
                String string = json.getString(PROP_CHECK_LIST_START_TIME);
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
                json.remove(PROP_CHECK_LIST_START_TIME);               
            }
            else        
            {
                json.put(PROP_CHECK_LIST_START_TIME, time.format(DateTimeFormatter.ISO_TIME)); 
            }
            firePropertyChange(PROP_CHECK_LIST_START_TIME, oldValue, time); 
        } 
        
        @Override
        public LocalDate getEndDate() 
        {
            if(json.has(PROP_CHECK_LIST_END_DATE))
            {
                String string = json.getString(PROP_CHECK_LIST_END_DATE);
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
                json.remove(PROP_CHECK_LIST_END_DATE);
            }
            else
            {
                json.put(PROP_CHECK_LIST_END_DATE, date.format(DateTimeFormatter.ISO_DATE));
            }
            firePropertyChange(PROP_CHECK_LIST_END_DATE, oldValue, date);
        }         

        @Override
        public LocalTime getEndTime() 
        {
            if(json.has(PROP_CHECK_LIST_END_TIME))
            {
                String string = json.getString(PROP_CHECK_LIST_END_TIME);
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
                json.remove(PROP_CHECK_LIST_END_TIME);               
            }
            else        
            {
                json.put(PROP_CHECK_LIST_END_TIME, time.format(DateTimeFormatter.ISO_TIME)); 
            }
            firePropertyChange(PROP_CHECK_LIST_END_TIME, oldValue, time);             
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
            jsons = new JSONArray();
            for(TrelloCheckListItem item : getItems())
            {
                jsons.put(item.getJson());
            }                        
            card.setCheckLists(jsons.toString());            
        }

        @Override
        public void propertyChange(PropertyChangeEvent evt) 
        {
            card.setCheckLists(jsons.toString());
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
            card.setCheckLists(jsons.toString());
            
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
