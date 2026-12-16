/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.trello;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import javax.swing.AbstractAction;
import openpkm.base.SourceProvider;
import org.openide.filesystems.FileObject;

/**
 *
 * @author Rok Koren
 */
public abstract class TrelloCardProvider extends AbstractAction implements SourceProvider<TrelloCard>
{
    public static final String PROP_TRELLO_SYNC_CARD = "trello.sync.card"; 

    protected static final String ROOT_FOLDER = "trello";          

    protected Map<String, TrelloCard> cards; 
    protected FileObject rootDir;            

    protected final TrelloCardFactory factory;    

    public TrelloCardProvider(TrelloCardFactory factory)
    {
        super("Synchronize Trello Cards");
        this.factory = factory;                            
    } 
    
    @Override
    public boolean isLiteratureNoteProvider()
    {
        return false;
    }

    @Override
    public TrelloCardFactory getFactory()
    {
        return factory;
    }                

    @Override
    public String getName()
    {
        return ROOT_FOLDER;
    }       

    @Override
    public String getDisplayName() 
    {
        return "Trello Cards";
    }                

    @Override
    public TrelloCard getSource(String sourceID)
    {
        return getCardsById().get(sourceID);
    }                                 

    public abstract Map<String, TrelloCard> getCardsById();
    public abstract Properties createCard(String listID, String name, String description);
    
    /*
    public abstract TrelloAccount getAccount();
    public abstract void createLink(TrelloList list, String url);
    */

    public Collection<TrelloCard> getCards()
    {
        return Collections.unmodifiableCollection(getCardsById().values());
    }      

    @Override
    public boolean contains(FileObject file) 
    {
        return getCardsById().containsKey(file.getName());
    }              
}
