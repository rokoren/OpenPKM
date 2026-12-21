/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.raindrop;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;
import org.openide.DialogDisplayer;
import org.openide.NotifyDescriptor;
import org.openide.util.Exceptions;

/**
 *
 * @author Rok Koren
 */
public class RaindropUtils 
{
    public static RaindropUser getUser(String token, String title)
    {
        // Construct the URL for the Raindrop.io API endpoint
        String apiUrl = "https://api.raindrop.io/rest/v1/user";

        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(apiUrl);

            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();

            // Set the request method to GET
            connection.setRequestMethod("GET");

            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + token);

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                // Parse the JSON response
                return getUser(response.toString());
            } 
            else 
            {
                NotifyDescriptor d = new NotifyDescriptor(
                        "Get User Raindrop.io API Request failed. Response Code: " + responseCode, // message
                        title, // title
                        NotifyDescriptor.DEFAULT_OPTION, // option type
                        NotifyDescriptor.WARNING_MESSAGE, // message type
                        null, // custom buttons (as Object[])
                        null); // default value
                DialogDisplayer.getDefault().notify(d);
            }                
        }
        catch(IOException e)
        {
            Exceptions.printStackTrace(e);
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
    
    public static RaindropUser getUser(String jsonResponse)
    {
        // Create a JSON object from the response string
        JSONObject jsonObject = new JSONObject(jsonResponse);
        JSONObject user = jsonObject.getJSONObject("user");
        JSONObject files = user.getJSONObject("files");
        int userID = user.getInt("_id");
        int filesUsed = files.getInt("used");
        int filesSize = files.getInt("size");
        String name = user.getString("name");
        String fullName = user.getString("fullName");
        String email = user.getString("email");
        String avatar = user.getString("avatar");
        boolean pro = user.getBoolean("pro");
        
        RaindropUser raindropUser = new RaindropUser(userID); 
        raindropUser.setName(name);
        raindropUser.setFulName(fullName);
        raindropUser.setEmail(email);
        raindropUser.setFilesSize(filesSize);
        raindropUser.setFilesUsed(filesUsed);
        raindropUser.setPro(pro);
        raindropUser.setAvatar(avatar);

        /*
        // Example: Extracting an array from the JSON response
        JSONObject collections = (JSONObject) user.getJSONArray("groups").get(0);
        JSONArray collectionsArray = collections.getJSONArray("collections");

        // Iterate through the array and print some information
        for (int i = 0; i < collectionsArray.length(); i++) 
        {
            raindropUser.getRootCollections().add(collectionsArray.getInt(i));
        }
        */

        return raindropUser;
    }  
    
    public static List<RaindropTag> getTags(RaindropAccount account, RaindropCollection collection)
    {
        // Construct the URL for the Raindrop.io API endpoint
        String apiUrl = "https://api.raindrop.io/rest/v1/tags/";

        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(apiUrl + collection.getCollectionID());

            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();

            // Set the request method to GET
            connection.setRequestMethod("GET");

            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + account.getToken());

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                // Parse the JSON response
                return getTags(account, collection, response.toString());
            } 
            else 
            {
                NotifyDescriptor d = new NotifyDescriptor(
                        "Get Tags Raindrop.io API Request failed. Response Code: " + responseCode, // message
                        collection.getTitle(), // title
                        NotifyDescriptor.DEFAULT_OPTION, // option type
                        NotifyDescriptor.WARNING_MESSAGE, // message type
                        null, // custom buttons (as Object[])
                        null); // default value
                DialogDisplayer.getDefault().notify(d);
            }                
        }
        catch(IOException e)
        {
            Exceptions.printStackTrace(e);
        }
        finally
        {
            if(connection != null)
            {
                // Close the connection
                connection.disconnect();                  
            }
        }

        return Collections.EMPTY_LIST;
    }  

    private static List<RaindropTag> getTags(RaindropAccount account, RaindropCollection collection, String jsonResponse)
    {
        List<RaindropTag> tags = new ArrayList<>();
        // Create a JSON object from the response string
        JSONObject jsonObject = new JSONObject(jsonResponse);

        // Example: Extracting an array from the JSON response
        JSONArray raindropsArray = jsonObject.getJSONArray("items");

        // Iterate through the array and print some information
        for (int i = 0; i < raindropsArray.length(); i++) 
        {
            JSONObject json = raindropsArray.getJSONObject(i);
            String tag = json.getString("_id");
            int count = json.getInt("count");        

            RaindropTag raindropTag = new RaindropTag(account, collection, tag);
            raindropTag.setCount(count);
            tags.add(raindropTag);
        }
        return tags;
    } 
    
    public static List<RaindropCollection> getRootCollections(RaindropAccount account)
    {
        // Construct the URL for the Raindrop.io API endpoint
        String apiUrl = "https://api.raindrop.io/rest/v1/collections";

        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(apiUrl);

            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();

            // Set the request method to GET
            connection.setRequestMethod("GET");

            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + account.getToken());

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                // Parse the JSON response
                return getRootCollections(response.toString());
            } 
            else 
            {
                NotifyDescriptor d = new NotifyDescriptor(
                        "Get Root Collections Raindrop.io API Request failed. Response Code: " + responseCode, // message
                        account.getTitle(), // title
                        NotifyDescriptor.DEFAULT_OPTION, // option type
                        NotifyDescriptor.WARNING_MESSAGE, // message type
                        null, // custom buttons (as Object[])
                        null); // default value
                DialogDisplayer.getDefault().notify(d);
            }                
        }
        catch(IOException e)
        {
            Exceptions.printStackTrace(e);
        }
        finally
        {
            if(connection != null)
            {
                // Close the connection
                connection.disconnect();                  
            }
        }                  
        return Collections.EMPTY_LIST;
    }  
    
    private static List<RaindropCollection> getRootCollections(String jsonResponse)
    {
        List<RaindropCollection> collections = new ArrayList<>();
        // Create a JSON object from the response string
        JSONObject jsonObject = new JSONObject(jsonResponse);

        // Example: Extracting an array from the JSON response
        JSONArray raindropsArray = jsonObject.getJSONArray("items");

        // Iterate through the array and print some information
        for (int i = 0; i < raindropsArray.length(); i++) 
        {
            JSONObject collection = raindropsArray.getJSONObject(i);
            int collectionID = collection.getInt("_id");
            String title = collection.getString("title");
            String description = collection.getString("description");
            String lastAction = collection.getString("lastAction");
            String lastUpdate = collection.getString("lastUpdate");  
            int count = collection.getInt("count");
            boolean share = collection.getBoolean("public");
            String cover = (String) collection.getJSONArray("cover").get(0);            

            RaindropCollection raindropCollection = new RaindropRootCollection(collectionID, share);
            raindropCollection.setTitle(title);
            raindropCollection.setDescription(description);
            raindropCollection.setCover(cover);            
            raindropCollection.setCount(count);
            collections.add(raindropCollection);
        }
        return collections;
    }     
    
    public static List<RaindropChildrenCollection> getChildrenCollections(RaindropAccount account)
    {
        // Construct the URL for the Raindrop.io API endpoint
        String apiUrl = "https://api.raindrop.io/rest/v1/collections/childrens";

        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(apiUrl);

            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();

            // Set the request method to GET
            connection.setRequestMethod("GET");

            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + account.getToken());

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                // Parse the JSON response
                return  getChildrenCollections(response.toString());
            } 
            else 
            {
                NotifyDescriptor d = new NotifyDescriptor(
                        "Get Children Collections Raindrop.io API Request failed. Response Code: " + responseCode, // message
                        account.getTitle(), // title
                        NotifyDescriptor.DEFAULT_OPTION, // option type
                        NotifyDescriptor.WARNING_MESSAGE, // message type
                        null, // custom buttons (as Object[])
                        null); // default value
                DialogDisplayer.getDefault().notify(d);
            }                
        }
        catch(IOException e)
        {
            Exceptions.printStackTrace(e);
        }
        finally
        {
            if(connection != null)
            {
                // Close the connection
                connection.disconnect();                  
            }
        }

        return Collections.EMPTY_LIST;
    }  

    private static List<RaindropChildrenCollection> getChildrenCollections(String jsonResponse)
    {
        List<RaindropChildrenCollection> collections = new ArrayList<>();
        // Create a JSON object from the response string
        JSONObject jsonObject = new JSONObject(jsonResponse);

        // Example: Extracting an array from the JSON response
        JSONArray raindropsArray = jsonObject.getJSONArray("items");

        // Iterate through the array and print some information
        for (int i = 0; i < raindropsArray.length(); i++) 
        {
            JSONObject collection = raindropsArray.getJSONObject(i);
            if(collection.has("parent") && !collection.isNull("parent"))
            {
                JSONObject parent = collection.getJSONObject("parent");
                int parentID = parent.getInt("$id");
                
                int collectionID = collection.getInt("_id");
                String title = collection.getString("title");
                String description = collection.getString("description");
                String lastAction = collection.getString("lastAction");
                String lastUpdate = collection.getString("lastUpdate");  
                int count = collection.getInt("count");
                boolean share = collection.getBoolean("public");                

                RaindropChildrenCollection raindropCollection = new RaindropChildrenCollection(collectionID, parentID, share);
                raindropCollection.setTitle(title);
                raindropCollection.setDescription(description);
                raindropCollection.setCount(count);
                collections.add(raindropCollection);                

                if(!collection.getJSONArray("cover").isEmpty())
                {
                    String cover = (String) collection.getJSONArray("cover").get(0); 
                    raindropCollection.setCover(cover);
                }                 
            }           
        }
        return collections;
    }   
    
    public static List<Properties> getRaindrops(RaindropAccount account, RaindropCollection collection, RaindropFactory factory)
    {
        // Construct the URL for the Raindrop.io API endpoint
        String apiUrl = "https://api.raindrop.io/rest/v1/raindrops/";

        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(apiUrl + collection.getCollectionID());

            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();

            // Set the request method to GET
            connection.setRequestMethod("GET");

            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + account.getToken());

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                // Parse the JSON response
                return getRaindrops(account, collection, response.toString(), factory);
            } 
            else 
            {
                NotifyDescriptor d = new NotifyDescriptor(
                        "Get Raindrops Raindrop.io API Request failed. Response Code: " + responseCode, // message
                        collection.getTitle(), // title
                        NotifyDescriptor.DEFAULT_OPTION, // option type
                        NotifyDescriptor.WARNING_MESSAGE, // message type
                        null, // custom buttons (as Object[])
                        null); // default value
                DialogDisplayer.getDefault().notify(d);
            }                
        }
        catch(IOException e)
        {
            Exceptions.printStackTrace(e);
        }
        finally
        {
            if(connection != null)
            {
                // Close the connection
                connection.disconnect();                  
            }
        }

        return Collections.EMPTY_LIST;
    }   
    
    private static List<Properties> getRaindrops(RaindropAccount account, RaindropCollection collection, String jsonResponse, RaindropFactory factory)
    {
        List<Properties> raindrops = new ArrayList<>();
        // Create a JSON object from the response string
        JSONObject jsonObject = new JSONObject(jsonResponse);

        // Example: Extracting an array from the JSON response
        JSONArray raindropsArray = jsonObject.getJSONArray("items");

        // Iterate through the array and print some information
        for (int i = 0; i < raindropsArray.length(); i++) 
        {
            JSONObject json = raindropsArray.getJSONObject(i);                             
            Properties raindrop = factory.getRaindrop(account, collection, json);
            if(raindrop != null)
            {
                raindrops.add(raindrop);                      
            }              
        }
        return raindrops;
    }  

    public static Properties createRaindrop(RaindropAccount account, RaindropCollection collection, String link, boolean important, Set<String> tags, String note, RaindropFactory factory)
    {
        // Construct the URL for the Raindrop.io API endpoint
        String apiUrl = "https://api.raindrop.io/rest/v1/raindrop";

        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(apiUrl);

            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();

            // Set the request method to POST
            connection.setRequestMethod("POST");

            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + account.getToken());
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setDoOutput(true);
            
            JSONObject json = new JSONObject();
            json.put("collection", new JSONObject().put("$id", collection.getCollectionID()));
            json.put("link", link);
            json.put("important", important);
            if(!tags.isEmpty())
            {
                JSONArray tags1 = new JSONArray();
                for(String tag : tags)
                {
                    tags1.put(tag);
                }  
                json.put("tags", tags1);
            }
            if(note != null)
            {
                json.put("note", note);                
            }              
            json.put("pleaseParse", new JSONObject());
            
            try (OutputStream os = connection.getOutputStream()) {
                /*
                System.out.println("JSON:" + json.toString());
                byte[] input = json.toString().getBytes("utf-8");
                os.write(input, 0, input.length);		
                */

                System.out.println("Link:" + link);
                Writer writer = new OutputStreamWriter(os);
                json.write(writer);
                writer.close();
            }         

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                // Parse the JSON response
                return getRaindrop(account, collection, response.toString(), factory);
            } 
            else 
            {
                NotifyDescriptor d = new NotifyDescriptor(
                        "Create Raindrop Raindrop.io API Request failed. Response Code: " + responseCode, // message
                        collection.getTitle(), // title
                        NotifyDescriptor.DEFAULT_OPTION, // option type
                        NotifyDescriptor.WARNING_MESSAGE, // message type
                        null, // custom buttons (as Object[])
                        null); // default value
                DialogDisplayer.getDefault().notify(d);
            }                
        }
        catch(IOException e)
        {
            Exceptions.printStackTrace(e);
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
    
    public static boolean removeRaindrop(RaindropAccount account, int raindropID)
    {
        // Construct the URL for the Raindrop.io API endpoint
        String apiUrl = "https://api.raindrop.io/rest/v1/raindrop/";

        HttpURLConnection connection = null;
        try
        {
            URL url = new URL(apiUrl + raindropID);

            // Open a connection to the URL
            connection = (HttpURLConnection) url.openConnection();

            // Set the request method to DELETE
            connection.setRequestMethod("DELETE");

            // Set the API key in the request header
            connection.setRequestProperty("Authorization", "Bearer " + account.getToken());                            

            // Get the response code
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read the response from the API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                
                // Create a JSON object from the response string
                JSONObject jsonObject = new JSONObject(response.toString());

                return jsonObject.getBoolean("result");
            } 
            else 
            {
                NotifyDescriptor d = new NotifyDescriptor(
                        "Remove Raindrop Raindrop.io API Request failed. Response Code: " + responseCode, // message
                        account.getTitle(), // title
                        NotifyDescriptor.DEFAULT_OPTION, // option type
                        NotifyDescriptor.WARNING_MESSAGE, // message type
                        null, // custom buttons (as Object[])
                        null); // default value
                DialogDisplayer.getDefault().notify(d);
            }                
        }
        catch(IOException e)
        {
            Exceptions.printStackTrace(e);
        }
        finally
        {
            if(connection != null)
            {
                // Close the connection
                connection.disconnect();                  
            }
        }

        return false;
    }      
    
    private static Properties getRaindrop(RaindropAccount account, RaindropCollection collection, String jsonResponse, RaindropFactory factory)
    {
        // Create a JSON object from the response string
        JSONObject jsonObject = new JSONObject(jsonResponse);
        
        boolean result = jsonObject.getBoolean("result");
        
        if(result)
        {
            JSONObject item = jsonObject.getJSONObject("item");
            return factory.getRaindrop(account, collection, item);
        }
        return null;
    }       
}
