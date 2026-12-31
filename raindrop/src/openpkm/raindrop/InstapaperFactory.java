/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.raindrop;

import openpkm.base.SourceFactory;
import org.json.JSONObject;
import openpkm.base.InstapaperBookmark;

/**
 *
 * @author Rok Koren
 */
public interface InstapaperFactory extends SourceFactory<InstapaperBookmark>
{    
    InstapaperBookmark getBookmark(JSONObject json);
}
