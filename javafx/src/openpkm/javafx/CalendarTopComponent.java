/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/NetBeansModuleDevelopment-files/templateTopComponent637.java to edit this template
 */
package openpkm.javafx;

import com.calendarfx.model.Calendar;
import com.calendarfx.model.CalendarEvent;
import com.calendarfx.model.CalendarSource;
import com.calendarfx.model.Entry;
import com.calendarfx.view.CalendarView;
import com.calendarfx.view.DateControl;
import com.calendarfx.view.DayEntryView;
import com.calendarfx.view.DayView;
import com.calendarfx.view.page.DayPage;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Skin;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import openpkm.base.CollectionsGraphProvider;
import openpkm.base.CollectionsProvider;
import openpkm.base.GtdCollection;
import openpkm.base.Source;
import openpkm.base.SourceEventsListener;
import openpkm.base.SourceProviderWrapper;
import openpkm.base.SourceProviders;
import org.netbeans.api.project.Project;
import org.netbeans.api.project.ProjectInformation;
import org.netbeans.api.project.ProjectUtils;
import org.netbeans.api.project.ui.OpenProjects;
import org.netbeans.api.settings.ConvertAsProperties;
import org.openide.awt.ActionID;
import org.openide.awt.ActionReference;
import org.openide.cookies.OpenCookie;
import org.openide.filesystems.FileObject;
import org.openide.loaders.DataObject;
import org.openide.loaders.DataObjectNotFoundException;
import org.openide.windows.TopComponent;
import org.openide.util.NbBundle.Messages;
import org.openide.util.RequestProcessor;

/**
 * Top component which displays something.
 */
@ConvertAsProperties(
        dtd = "-//openpkm.javafx//Calendar//EN",
        autostore = false
)
@TopComponent.Description(
        preferredID = "CalendarTopComponent",
        iconBase = "openpkm/javafx/resources/calendar.png",
        persistenceType = TopComponent.PERSISTENCE_ALWAYS
)
@TopComponent.Registration(mode = "editor", openAtStartup = true)
@ActionID(category = "Window", id = "openpkm.javafx.CalendarTopComponent")
@ActionReference(path = "Menu/Window" /*, position = 333 */)
@TopComponent.OpenActionRegistration(
        displayName = "#CTL_CalendarAction",
        preferredID = "CalendarTopComponent"
)
@Messages({
    "CTL_CalendarAction=Calendar",
    "CTL_CalendarTopComponent=Calendar Window",
    "HINT_CalendarTopComponent=This is a Calendar window"
})
public final class CalendarTopComponent extends TopComponent implements SourceEventsListener, ChangeListener, Runnable
{
    private static final Logger LOG = Logger.getLogger(CalendarTopComponent.class.getName());  
    
    private static final RequestProcessor RP = new RequestProcessor(CalendarTopComponent.class);     
    
    private final Map<Project, CalendarSource> calendarSourceMap = new HashMap<>();
    private final Map<String, Calendar> calendarMap = new HashMap<>();
    private final Map<String, Entry> entryMap = new HashMap<>();
    
    private CalendarView calendarView;
    private JFXPanel panel;
    
    public CalendarTopComponent() 
    { 
        initComponents();
        setName(Bundle.CTL_CalendarTopComponent());
        setToolTipText(Bundle.HINT_CalendarTopComponent());

        panel = new JFXPanel();
        add(panel);
        
        Platform.runLater(new Runnable() 
        {
            @Override
            public void run() 
            {                                              
                calendarView = new CalendarView(); 
                calendarView.setShowAddCalendarButton(false);
                calendarView.setShowSearchField(true);
                calendarView.setShowSearchResultsTray(true);
                calendarView.setEnableTimeZoneSupport(false);                
                calendarView.setRequestedTime(LocalTime.now());                            
                calendarView.setEntryFactory(param -> null);
                calendarView.setContextMenuCallback(param -> null);
                calendarView.setEntryContextMenuCallback(param -> null);
                
                calendarView.setEntryDetailsPopOverContentCallback(param -> null);
                calendarView.setEntryDetailsCallback(param -> openEntry(param));                  
                calendarView.getStylesheets().add(getClass().getResource("/openpkm/javafx/resources/checklist-day-entry-view.css").toExternalForm());  
                
                DayPage dayPage = calendarView.getDayPage();

                DayView dayView = dayPage.getDetailedDayView().getDayView();

                dayView.setEntryViewFactory(
                    entry -> new CalendarDayEntryView(entry)
                );                                                
                                       
                Thread updateTimeThread = new Thread("Calendar: Update Time Thread") {
                    @Override
                    public void run() {
                        while (true) {
                            Platform.runLater(() -> {
                                calendarView.setToday(LocalDate.now());
                                calendarView.setTime(LocalTime.now());
                            });

                            try {
                                // update every 10 seconds
                                sleep(10000);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }

                        }
                    }
                };

                updateTimeThread.setPriority(Thread.MIN_PRIORITY);
                updateTimeThread.setDaemon(true);
                updateTimeThread.start();                
                                                           
                Scene scene = new Scene(calendarView);                                
                panel.setScene(scene);
            }
        });          
    }
    
    private Boolean openEntry(DateControl.EntryDetailsParameter event)
    {
        if(event.getEntry() instanceof CalendarEntry entry)
        {
            DataObject data = entry.getUserObject();
            OpenCookie open = data.getCookie (OpenCookie.class);
            open.open();   
            return true;  
        }
        return false;
    }   
    
    private Calendar getCalendar(CalendarEntryProvider entryProvider)
    {
        if(entryProvider instanceof CollectionsProvider provider)
        {
            if(!provider.getCollections().isEmpty())
            {                
                return calendarMap.get(provider.getCollections().iterator().next());
            }
        }
        return null;
    }
    
    private CalendarSource createCalendarSource(Project project)
    {
        List<Calendar> calendars = new ArrayList();
        
        CollectionsGraphProvider collectionsProvider = project.getLookup().lookup(CollectionsGraphProvider.class);
        if(collectionsProvider != null)
        {
            for(GtdCollection collection : collectionsProvider.getRootCollections())
            {
                if(collection instanceof CalendarProvider provider)
                {
                    Calendar calendar = new Calendar(provider.getTitle());
                    calendar.addEventHandler(evt -> handleEvent(evt));                  
                    calendar.setStyle(provider.getStyle().getStyle());  
                    calendars.add(calendar);
                    calendarMap.put(collection.getCollectionID(), calendar);                      
                }
            }
        }
        
        if(project instanceof SourceProviders providers)
        {
            try
            {
                
                for(FileObject file : providers.getDataDirectory().getChildren())
                {
                    if(file.isData())
                    {
                        try
                        {
                            final DataObject data = DataObject.find(file);  
                            
                            SourceProviderWrapper sourceProvider = data.getLookup().lookup(SourceProviderWrapper.class);
                            if(sourceProvider != null)
                            {
                                Source source = sourceProvider.getSource();
                                if(source instanceof CalendarEntryProvider entryProvider)
                                { 
                                    Calendar calendar = getCalendar(entryProvider);
                                    if(calendar != null)
                                    {
                                        if(entryProvider.getStartDate() != null && entryProvider.getEndDate() != null)
                                        {
                                            LOG.fine("Source ID " + source.getSourceID() + ", File: " + file.getName());

                                            Platform.runLater(new Runnable() 
                                            {
                                                @Override
                                                public void run() 
                                                {
                                                    Entry entry = new CalendarEntry(entryProvider);
                                                    entry.setId(entryProvider.getEntryID());
                                                    entry.setUserObject(data);
                                                    entry.changeStartDate(entryProvider.getStartDate());     
                                                    entry.changeEndDate(entryProvider.getEndDate());       
                                                    entry.setHidden(entryProvider.isHidden());                                        
                                                    entry.setFullDay(entryProvider.isFullDay());  

                                                    calendar.addEntry(entry);   
                                                    entryMap.put(entryProvider.getEntryID(), entry); 
                                                }
                                            });                                             
                                        }                                   

                                        if(entryProvider instanceof CalendarEntryProvider2 entryProvider2)
                                        {
                                            CalendarEntryFactory factory = entryProvider2.getCalendarEntryFactory();
                                            if(factory != null)
                                            {
                                                for(CalendarEntryProvider provider : factory.getEntries())
                                                {
                                                    boolean isDate = provider.getStartDate() != null && provider.getEndDate() != null;
                                                    boolean isTime = provider.getStartTime() != null && provider.getEndTime() != null;
                                                    if(isDate && isTime)
                                                    {
                                                        Platform.runLater(new Runnable() 
                                                        {
                                                            @Override
                                                            public void run() 
                                                            {
                                                                Entry entry = new CalendarEntry(provider);
                                                                entry.setId(provider.getEntryID());
                                                                entry.setUserObject(data);
                                                                entry.setFullDay(provider.isFullDay()); 
                                                                entry.setHidden(provider.isHidden());
                                                                entry.changeStartDate(provider.getStartDate());                                                     
                                                                entry.changeStartTime(provider.getStartTime());
                                                                entry.changeEndDate(provider.getEndDate()); 
                                                                entry.changeEndTime(provider.getEndTime());                                                     

                                                                calendar.addEntry(entry);
                                                                entryMap.put(provider.getEntryID(), entry); 
                                                            }
                                                        });                                                        
                                                    }                                  
                                                }                                 
                                                factory.addListener(this);                                      
                                            }                                             
                                        }                                      
                                    }                                                                            
                                }
                            }                                                        
                        }
                        catch(DataObjectNotFoundException e)
                        {
                            LOG.warning(e.getMessage());
                        }
                    }                    
                }                  
                providers.addSourceListener(this);
                
                ProjectInformation info = ProjectUtils.getInformation(project);
                CalendarSource calendarSource = new CalendarSource(info.getDisplayName());
                calendarSource.getCalendars().addAll(calendars);
                calendarSourceMap.put(project, calendarSource);         
                return calendarSource;                   
            }
            catch(IOException e)
            {
                LOG.warning(e.getMessage());
            }                         
        }             
        return null;                     
    } 
    
    private void handleEvent(Event event)
    {
        if(event.getEventType() == CalendarEvent.ENTRY_INTERVAL_CHANGED)
        {
            CalendarEvent calendarEvent = (CalendarEvent)event;
            if(calendarEvent.getEntry() instanceof CalendarEntry entry)
            {
                entry.modify();
            }
        }
        /*
        else if(event.getEventType() == CalendarEvent.ENTRY_CALENDAR_CHANGED)
        {
            CalendarEvent calendarEvent = (CalendarEvent)event;
            if(calendarEvent.isEntryRemoved())
            {
                Entry<AbstractAction> entry = (Entry<AbstractAction>)calendarEvent.getEntry();
                Calendar calendar = calendarEvent.getCalendar();
                AbstractAction action = entry.getUserObject();
                if(action != null)
                {
                    action.delete();                     
                }                               
            }                   
        }
        */
    }    

    @Override
    public void run()
    {
        List<CalendarSource> calendarSources = new ArrayList();
        
        Project[] projects = OpenProjects.getDefault().getOpenProjects();        
        for (Project project : projects)
        {
            CalendarSource calendarSource = createCalendarSource(project);
            if(calendarSource != null)
            {
                calendarSources.add(calendarSource);                   
            }
        }         
        
        Platform.runLater(new Runnable() 
        {
            @Override
            public void run() 
            {                  
                calendarView.getCalendarSources().clear();
                calendarView.getCalendarSources().setAll(calendarSources);
            }
        });                 
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.LINE_AXIS));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
    @Override
    public void componentOpened() {
        // TODO add custom code on component opening
        System.out.println("javafx.runtime.version: " + System.getProperty("javafx.runtime.version"));        
        entryMap.clear();        
        calendarMap.clear();
        calendarSourceMap.clear();
        RP.post(this, 5000);        
    }

    @Override
    public void componentClosed() {
        // TODO add custom code on component closing
    }

    void writeProperties(java.util.Properties p) {
        // better to version settings since initial version as advocated at
        // http://wiki.apidesign.org/wiki/PropertyFiles
        p.setProperty("version", "1.0");
        // TODO store your settings
    }

    void readProperties(java.util.Properties p) {
        String version = p.getProperty("version");
        // TODO read your settings according to their version
    }  

    @Override
    public void sourceAdded(Source source) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void sourceDeleted(Source source) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void sourceModified(Source source) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void stateChanged(ChangeEvent ce) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private static class CalendarDayEntryView extends DayEntryView
    {
        public CalendarDayEntryView(Entry<?> entry) 
        {
            super(entry);
        }

        @Override
        protected Skin<?> createDefaultSkin() 
        {
            return new CalendarDayEntryViewSkin(this);
        }  
    }
}
