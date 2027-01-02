/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.instapaper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.logging.Logger;
import openpkm.instapaper.InstapaperService;
import org.json.JSONArray;
import org.json.JSONObject;
import org.openide.util.lookup.ServiceProvider;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service=InstapaperService.class)
public class InstapaperServiceImpl implements InstapaperService
{
    private static final String BASE_URL = "https://www.instapaper.com/api/2/";
    
    private static final Logger LOG = Logger.getLogger(InstapaperService.class.getName());  
    
    @Override
    public JSONObject getAccount(String accessToken)
    {
        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(BASE_URL + "me");
            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();
            // Set the request method to GET
            connection.setRequestMethod("GET");
            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + accessToken);

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) 
            {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) 
                {
                    response.append(line);
                }

                reader.close();

                // Parse the JSON response
                return new JSONObject(response.toString());
            } 
            else 
            {
                LOG.info("Get Account API request failed. Response code: " + responseCode);
            }                
        }
        catch(IOException e)
        {
            LOG.warning(e.getMessage());
        }
        finally
        {
            if(connection != null)
            {
                // Close the connection
                connection.disconnect();                  
            }
        }                  
        return null;        
    }  

    @Override
    public JSONArray getFolders(String accessToken)
    {
        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(BASE_URL + "folders");
            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();
            // Set the request method to GET
            connection.setRequestMethod("GET");
            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + accessToken);

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) 
            {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) 
                {
                    response.append(line);
                }

                reader.close();
                
                JSONObject json = new JSONObject(response.toString());

                // Parse the JSON response
                return json.getJSONArray("folders");
            } 
            else 
            {
                LOG.info("Get Folders API request failed. Response code: " + responseCode);
            }                
        }
        catch(IOException e)
        {
            LOG.warning(e.getMessage());
        }
        finally
        {
            if(connection != null)
            {
                // Close the connection
                connection.disconnect();                  
            }
        }                  
        return null;        
    } 
    
    @Override
    public JSONArray getTags(String accessToken)
    {
        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(BASE_URL + "tags");
            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();
            // Set the request method to GET
            connection.setRequestMethod("GET");
            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + accessToken);

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) 
            {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) 
                {
                    response.append(line);
                }

                reader.close();
                
                JSONObject json = new JSONObject(response.toString());

                // Parse the JSON response
                return json.getJSONArray("tags");
            } 
            else 
            {
                LOG.info("Get Tags API request failed. Response code: " + responseCode);
            }                
        }
        catch(IOException e)
        {
            LOG.warning(e.getMessage());
        }
        finally
        {
            if(connection != null)
            {
                // Close the connection
                connection.disconnect();                  
            }
        }                  
        return null;        
    }     
    
    @Override
    public JSONObject getBookmarks(String accessToken, LocalDateTime since)
    {
        HttpURLConnection connection = null;
        try
        {
            StringBuilder sb = new StringBuilder(BASE_URL + "bookmarks");
            if(since == null)
            {
                LocalDateTime time = LocalDateTime.now().minusDays(1);
                sb.append("?since=" + time.atZone(ZoneId.systemDefault()).toEpochSecond()); 
            }
            else
            {                             
                sb.append("?since=" + since.atZone(ZoneId.systemDefault()).toEpochSecond());                
            }

            URL url = new URL(sb.toString());
            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();
            // Set the request method to GET
            connection.setRequestMethod("GET");
            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + accessToken);

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) 
            {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) 
                {
                    response.append(line);
                }

                reader.close();                
                return new JSONObject(response.toString());
            } 
            else 
            {
                LOG.info("Get User API request failed. Response code: " + responseCode);
            }                
        }
        catch(IOException e)
        {
            LOG.warning(e.getMessage());
        }
        finally
        {
            if(connection != null)
            {
                // Close the connection
                connection.disconnect();                  
            }
        }                  
        return null;        
    }   
    
    @Override
    public JSONArray getBookmarks(String accessToken, int folderID)
    {
        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(BASE_URL + "bookmarks?section=folder&folder_id=" + folderID);
            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();
            // Set the request method to GET
            connection.setRequestMethod("GET");
            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + accessToken);

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) 
            {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) 
                {
                    response.append(line);
                }

                reader.close();
                
                JSONObject json = new JSONObject(response.toString());

                // Parse the JSON response
                return json.getJSONArray("bookmarks");
            } 
            else 
            {
                LOG.info("Get User API request failed. Response code: " + responseCode);
            }                
        }
        catch(IOException e)
        {
            LOG.warning(e.getMessage());
        }
        finally
        {
            if(connection != null)
            {
                // Close the connection
                connection.disconnect();                  
            }
        }                  
        return null;        
    }     
}
