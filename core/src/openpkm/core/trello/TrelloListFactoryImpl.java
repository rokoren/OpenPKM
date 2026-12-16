/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.trello;

import com.julienvey.trello.domain.TList;
import java.util.Properties;
import java.util.logging.Logger;
import openpkm.trello.TrelloList;
import org.openide.util.lookup.ServiceProvider;
import openpkm.trello.TrelloListFactory;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service=TrelloListFactory.class)
public class TrelloListFactoryImpl implements TrelloListFactory
{            
    private static final Logger LOG = Logger.getLogger(TrelloListFactory.class.getName());    

    @Override
    public TrelloList getList(Properties props) 
    {
        return new TrelloListImpl(props);
    }
    
    @Override
    public TrelloList createList(TList list) 
    {
        Properties props = new Properties();
        props.setProperty(PROP_BOARD_ID, list.getIdBoard());
        props.setProperty(PROP_LIST_ID, list.getId());
        props.setProperty(PROP_LIST_NAME, list.getName());
        props.setProperty(PROP_LIST_POSITION, list.getPos() + "");          
        return new TrelloListImpl(props);
    }         
    
    private static final class TrelloListImpl implements TrelloList
    {         
        private final Properties props;         
        
        public TrelloListImpl(Properties props)
        {
            this.props = props;  
        }     

// TODO TrelloList        
        
        @Override
        public String getBoardID() 
        {
            return props.getProperty(PROP_BOARD_ID);
        } 
        
        @Override
        public String getListID() 
        {
            return props.getProperty(PROP_LIST_ID);
        }         
                
        @Override
        public String getListName() 
        {
            return props.getProperty(PROP_LIST_NAME);
        }                 

        @Override
        public Integer getListPosition() 
        {
            String string = props.getProperty(PROP_LIST_POSITION);
            if(string != null)
            {
                try
                {
                    return Integer.parseInt(string);                    
                }
                catch(NumberFormatException e)
                {
                    LOG.warning(e.getMessage());
                }
            }
            return null;
        }
        
        @Override
        public String toString()
        {
            return getListName();
        }
    }     
}
