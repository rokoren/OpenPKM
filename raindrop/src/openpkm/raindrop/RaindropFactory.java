/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.raindrop;

import java.util.Properties;
import openpkm.base.SourceFactory;
import org.json.JSONObject;
import org.openide.awt.NotificationDisplayer;

/**
 *
 * @author Rok Koren
 */
public interface RaindropFactory extends SourceFactory<Raindrop>
{    
    public Raindrop getRaindrop(Properties props);   
    Properties getRaindrop(RaindropAccount account, RaindropCollection collection, JSONObject json);
    String getCategory(Raindrop raindrop);
    
    public static NotificationDisplayer.Priority getPriority(Raindrop raindrop)
    {
        if(raindrop.isImportant())
        {
            return NotificationDisplayer.Priority.NORMAL;
        }
        return NotificationDisplayer.Priority.SILENT;
    }     
}
