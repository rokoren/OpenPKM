/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.instapaper;

import java.time.LocalDateTime;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 *
 * @author Rok Koren
 */
public interface InstapaperService 
{
    JSONObject getAccount(String accessToken);
    JSONArray getFolders(String accessToken);
    JSONArray getTags(String accessToken);
    JSONObject getBookmarks(String accessToken, LocalDateTime since);
    JSONArray getBookmarks(String accessToken, int folderID);
}
